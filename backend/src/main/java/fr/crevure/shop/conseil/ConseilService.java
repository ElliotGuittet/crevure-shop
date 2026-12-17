package fr.crevure.shop.conseil;

import fr.crevure.shop.conseil.dto.ConseilDto;
import fr.crevure.shop.conseil.dto.PieceConseilDto;
import fr.crevure.shop.services.exceptions.InvalidRequestException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ConseilService {

    private final CatalogueConseil catalogue;
    private final MoteurConfiguration moteur;
    private final RedacteurExplication redacteur;

    public ConseilService(CatalogueConseil catalogue, MoteurConfiguration moteur, RedacteurExplication redacteur) {
        this.catalogue = catalogue;
        this.moteur = moteur;
        this.redacteur = redacteur;
    }

    /**
     * Compose une configuration avec le budget restant, en gardant les pièces imposées.
     * Le budget de la réponse est le budget total : budget restant + prix des pièces imposées.
     */
    public ConseilDto conseiller(BigDecimal budgetRestant, List<Long> idsImposes) {
        List<Piece> pieces = catalogue.pieces();
        Map<Long, Piece> parId = pieces.stream().collect(Collectors.toMap(Piece::id, Function.identity()));
        Set<Long> imposes = new HashSet<>(idsImposes);
        List<Piece> imposees = imposes.stream()
                .map(id -> {
                    Piece p = parId.get(id);
                    if (p == null) {
                        throw new InvalidRequestException("La pièce " + id + " n'existe pas ou n'est pas en vente.");
                    }
                    return p;
                })
                .toList();

        long restantCentimes = budgetRestant.movePointRight(2).longValue();
        long imposeesCentimes = imposees.stream().mapToLong(Piece::centimes).sum();
        Map<String, Piece> config = moteur.composer(restantCentimes + imposeesCentimes, imposees, pieces);

        verifier(config, restantCentimes + imposeesCentimes, imposes);

        List<Piece> triees = config.values().stream()
                .sorted(Comparator.comparingInt(p -> Categories.TOUTES.indexOf(p.type())))
                .toList();
        BigDecimal budgetTotal = BigDecimal.valueOf(restantCentimes + imposeesCentimes, 2);
        BigDecimal total = BigDecimal.valueOf(MoteurConfiguration.total(config), 2);
        String explication = redacteur.expliquer(triees, imposes, budgetTotal, total);

        return new ConseilDto(UUID.randomUUID().toString(), budgetTotal,
                triees.stream().map(p -> PieceConseilDto.depuis(p, imposes.contains(p.id()))).toList(),
                total, explication);
    }

    /** Dernier contrôle avant de répondre : budget, pièces imposées gardées, compatibilité de l'ensemble. */
    private static void verifier(Map<String, Piece> config, long budgetCentimes, Set<Long> imposes) {
        if (MoteurConfiguration.total(config) > budgetCentimes) {
            throw new IllegalStateException("Configuration au-dessus du budget");
        }
        Set<Long> ids = config.values().stream().map(Piece::id).collect(Collectors.toSet());
        if (!ids.containsAll(imposes)) {
            throw new IllegalStateException("Pièce imposée perdue");
        }
        List<Piece> liste = List.copyOf(config.values());
        for (int i = 0; i < liste.size(); i++) {
            int index = i;
            Compatibilite.probleme(liste.get(i), liste.subList(0, index)).ifPresent(p -> {
                throw new IllegalStateException("Configuration incompatible : " + p);
            });
        }
    }
}
