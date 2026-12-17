package fr.crevure.shop.conseil;

import fr.crevure.shop.conseil.dto.ConseilDto;
import fr.crevure.shop.conseil.dto.DemandeAffinage;
import fr.crevure.shop.conseil.dto.DemandeMot;
import fr.crevure.shop.conseil.dto.PieceConseilDto;
import fr.crevure.shop.services.exceptions.InvalidRequestException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Modifie une configuration déjà proposée, à partir d'une phrase du client. */
@Service
public class AffinageService {

    private final CatalogueConseil catalogue;
    private final InterpreteDemande interprete;
    private final Affineur affineur;
    private final RedacteurExplication redacteur;

    AffinageService(CatalogueConseil catalogue, InterpreteDemande interprete, Affineur affineur,
                    RedacteurExplication redacteur) {
        this.redacteur = redacteur;
        this.catalogue = catalogue;
        this.interprete = interprete;
        this.affineur = affineur;
    }

    public ConseilDto affiner(String reference, DemandeAffinage demande) {
        List<Piece> pieces = catalogue.pieces();
        long budgetActuel = demande.budget().movePointRight(2).longValue();
        OptionalLong rallonge = Rallonge.nouveauBudget(demande.message(), budgetActuel);
        long budget = rallonge.orElse(budgetActuel);
        Set<Long> imposes = Set.copyOf(demande.imposeesOuVide());
        Map<String, Piece> actuelle = relire(demande.pieces(), pieces);

        Map<String, String> marques = Marques.demandees(demande.message());
        Optional<String> froid = Refroidissement.demande(demande.message())
                .filter(type -> !actuelle.containsKey(Categories.VENTIRAD)
                        || !type.equals(actuelle.get(Categories.VENTIRAD).sousType()));
        Map<String, Piece> nouvelle = froid.isPresent()
                ? affineur.changerRefroidissement(actuelle, imposes, budget, froid.get(), pieces)
                : !marques.isEmpty()
                ? affineur.changerMarques(actuelle, imposes, budget, marques, pieces)
                : affineur.affiner(actuelle, imposes, budget,
                        interprete.interpreter(reference, demande.message()), pieces, rallonge.isPresent());

        List<Piece> triees = nouvelle.values().stream()
                .sorted(Comparator.comparingInt(p -> Categories.TOUTES.indexOf(p.type())))
                .toList();
        String annonce = rallonge.isPresent() ? "Ton budget passe à %s €.\n".formatted(euros(budget)) : "";
        return new ConseilDto(reference, BigDecimal.valueOf(budget, 2),
                triees.stream().map(p -> PieceConseilDto.depuis(p, imposes.contains(p.id()))).toList(),
                BigDecimal.valueOf(MoteurConfiguration.total(nouvelle), 2),
                annonce + resumer(actuelle, nouvelle));
    }

    /** Le mot de l'IA pour la configuration affichée. */
    public String mot(DemandeMot demande) {
        Map<String, Piece> config = relire(demande.pieces(), catalogue.pieces());
        Set<Long> imposes = demande.imposees() == null ? Set.of() : Set.copyOf(demande.imposees());
        return redacteur.expliquer(config.values(), imposes, demande.budget(),
                BigDecimal.valueOf(MoteurConfiguration.total(config), 2));
    }

    /** La configuration envoyée par le navigateur est revérifiée : la base fait foi. */
    private static Map<String, Piece> relire(List<Long> ids, List<Piece> catalogue) {
        Map<Long, Piece> parId = catalogue.stream().collect(Collectors.toMap(Piece::id, Function.identity()));
        Map<String, Piece> config = new LinkedHashMap<>();
        List<Piece> deja = new ArrayList<>();
        for (Long id : ids) {
            Piece piece = parId.get(id);
            if (piece == null) {
                throw new InvalidRequestException("La pièce " + id + " n'existe pas ou n'est pas en vente.");
            }
            if (config.put(piece.type(), piece) != null) {
                throw new InvalidRequestException("Une seule pièce par catégorie.");
            }
            Compatibilite.probleme(piece, deja).ifPresent(p -> {
                throw new InvalidRequestException("Pièces incompatibles : " + p + ".");
            });
            deja.add(piece);
        }
        return config;
    }

    /** Les changements sont décrits en Java : les noms et les prix viennent de la base. */
    static String resumer(Map<String, Piece> avant, Map<String, Piece> apres) {
        String changements = Categories.TOUTES.stream()
                .map(type -> changement(avant.get(type), apres.get(type)))
                .filter(c -> c != null)
                .collect(Collectors.joining("\n"));
        return "%s\nLe total passe de %s € à %s €.".formatted(changements,
                euros(MoteurConfiguration.total(avant)), euros(MoteurConfiguration.total(apres)));
    }

    private static String changement(Piece avant, Piece apres) {
        if (avant == null && apres == null || avant != null && apres != null && avant.id() == apres.id()) {
            return null;
        }
        if (avant == null) {
            return "%s ajoutée : %s (%s €).".formatted(apres.categorie(), apres.nom(), euros(apres.centimes()));
        }
        if (apres == null) {
            return "%s retirée : %s (%s €).".formatted(avant.categorie(), avant.nom(), euros(avant.centimes()));
        }
        return "%s : %s (%s €) remplacé par %s (%s €).".formatted(avant.categorie(),
                avant.nom(), euros(avant.centimes()), apres.nom(), euros(apres.centimes()));
    }

    private static String euros(long centimes) {
        return BigDecimal.valueOf(centimes, 2).toPlainString().replace('.', ',');
    }
}
