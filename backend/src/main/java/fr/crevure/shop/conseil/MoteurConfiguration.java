package fr.crevure.shop.conseil;

import fr.crevure.shop.services.exceptions.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static fr.crevure.shop.conseil.Categories.*;

/**
 * Compose une configuration complète et compatible en Java, sans IA.
 * Chaque poste vise sa part du budget et y prend la pièce de plus grande {@link Piece#valeur()} ;
 * l'argent restant sert ensuite à monter en gamme les postes les plus utiles, sans dépasser un plafond par poste.
 */
@Component
public class MoteurConfiguration {

    /** Seuil sous lequel on tente d'abord un PC sans carte graphique (graphismes intégrés au processeur). */
    static final long SEUIL_CARTE_GRAPHIQUE_CENTIMES = 90_000;
    private static final double PLAFOND_PAR_POSTE = 1.5;

    private static final Map<String, Integer> PARTS_AVEC_GPU = Map.of(
            GPU, 36, CPU, 20, CARTE_MERE, 11, MEMOIRE, 9, STOCKAGE, 8, ALIMENTATION, 7, BOITIER, 5, VENTIRAD, 4);
    private static final Map<String, Integer> PARTS_SANS_GPU = Map.of(
            CPU, 32, CARTE_MERE, 18, MEMOIRE, 15, STOCKAGE, 14, ALIMENTATION, 9, BOITIER, 7, VENTIRAD, 5);

    private static final List<String> ORDRE_DE_CHOIX = List.of(GPU, CPU, CARTE_MERE, MEMOIRE, VENTIRAD, BOITIER, ALIMENTATION, STOCKAGE);
    private static final List<String> ORDRE_DE_MONTEE_EN_GAMME = List.of(GPU, CPU, MEMOIRE, STOCKAGE);
    private static final Comparator<Piece> MEILLEURE = Comparator.comparingDouble(Piece::valeur)
            .thenComparing(Piece::prix, Comparator.reverseOrder());

    public Map<String, Piece> composer(long budgetCentimes, List<Piece> imposees, List<Piece> catalogue) {
        Map<String, Piece> imposeesParType = verifierImposees(imposees);
        Map<String, List<Piece>> parType = catalogue.stream().collect(Collectors.groupingBy(Piece::type));

        boolean gpuImpose = imposeesParType.containsKey(GPU);
        List<Boolean> variantes = gpuImpose || budgetCentimes >= SEUIL_CARTE_GRAPHIQUE_CENTIMES
                ? List.of(true, false)
                : List.of(false, true);
        for (boolean avecGpu : variantes) {
            Map<String, Piece> config = composer(budgetCentimes, avecGpu, imposeesParType, parType, false);
            if (config != null) {
                return config;
            }
        }
        throw new InvalidRequestException(messageBudgetInsuffisant(budgetCentimes, imposeesParType, parType));
    }

    private Map<String, Piece> composer(long budget, boolean avecGpu, Map<String, Piece> imposees,
                                        Map<String, List<Piece>> parType, boolean auMoinsCher) {
        Map<String, Integer> parts = avecGpu ? PARTS_AVEC_GPU : PARTS_SANS_GPU;
        Piece cpuImpose = imposees.get(CPU);
        if (!avecGpu && (imposees.containsKey(GPU) || (cpuImpose != null && !cpuImpose.graphiqueIntegre()))) {
            return null;
        }
        Map<String, Piece> choisies = new LinkedHashMap<>(imposees);
        List<String> aChoisir = ORDRE_DE_CHOIX.stream()
                .filter(parts::containsKey)
                .filter(t -> !imposees.containsKey(t))
                .toList();

        for (int i = 0; i < aChoisir.size(); i++) {
            String type = aChoisir.get(i);
            List<String> suivants = aChoisir.subList(i + 1, aChoisir.size());
            long argent = budget - total(choisies);
            int partsRestantes = aChoisir.subList(i, aChoisir.size()).stream().mapToInt(parts::get).sum();
            long cible = argent * parts.get(type) / partsRestantes;

            List<Piece> faisables = candidats(type, choisies, avecGpu, parType).stream()
                    .filter(p -> p.centimes() + reserve(suivants, choisies, p, avecGpu, parType, false) <= argent)
                    .toList();
            if (faisables.isEmpty()) {
                return null;
            }
            if (!auMoinsCher) {
                List<Piece> confortables = faisables.stream()
                        .filter(p -> p.centimes() + reserve(suivants, choisies, p, avecGpu, parType, true) <= argent)
                        .toList();
                if (!confortables.isEmpty()) {
                    faisables = confortables;
                }
            }
            Piece choix = auMoinsCher ? faisables.getFirst() : choisir(faisables, choisies, cible);
            choisies.put(type, choix);
        }
        if (!auMoinsCher) {
            monterEnGamme(budget, choisies, imposees, parts, avecGpu, parType);
        }
        return choisies;
    }

    /**
     * Parmi les pièces souhaitables (voir {@link Adequation}) s'il y en a, sinon parmi toutes :
     * la meilleure qui tient dans la cible, à défaut la moins chère.
     */
    private static Piece choisir(List<Piece> faisables, Map<String, Piece> choisies, long cible) {
        List<Piece> souhaitables = faisables.stream().filter(p -> Adequation.souhaitable(p, choisies)).toList();
        List<Piece> pool = souhaitables.isEmpty() ? faisables : souhaitables;
        return pool.stream().filter(p -> p.centimes() <= cible).max(MEILLEURE).orElse(pool.getFirst());
    }

    private void monterEnGamme(long budget, Map<String, Piece> choisies, Map<String, Piece> imposees,
                               Map<String, Integer> parts, boolean avecGpu, Map<String, List<Piece>> parType) {
        int totalParts = parts.values().stream().mapToInt(Integer::intValue).sum();
        boolean change = true;
        while (change) {
            change = false;
            for (String type : ORDRE_DE_MONTEE_EN_GAMME) {
                if (!parts.containsKey(type) || imposees.containsKey(type)) {
                    continue;
                }
                Piece actuelle = choisies.get(type);
                long disponible = actuelle.centimes() + budget - total(choisies);
                long plafond = (long) (budget * PLAFOND_PAR_POSTE * parts.get(type) / totalParts);
                Map<String, Piece> autres = new LinkedHashMap<>(choisies);
                autres.remove(type);
                Optional<Piece> meilleure = candidats(type, autres, avecGpu, parType).stream()
                        .filter(p -> MEILLEURE.compare(p, actuelle) > 0 && p.valeur() > actuelle.valeur())
                        .filter(p -> p.centimes() <= disponible && p.centimes() <= Math.max(plafond, actuelle.centimes()))
                        .max(MEILLEURE);
                if (meilleure.isPresent()) {
                    choisies.put(type, meilleure.get());
                    change = true;
                }
            }
        }
    }

    /** Pièces du type compatibles avec celles déjà choisies, de la moins chère à la plus chère. */
    private List<Piece> candidats(String type, Map<String, Piece> choisies, boolean avecGpu, Map<String, List<Piece>> parType) {
        return parType.getOrDefault(type, List.of()).stream()
                .filter(p -> avecGpu || !type.equals(CPU) || p.graphiqueIntegre())
                .filter(p -> Compatibilite.probleme(p, choisies.values()).isEmpty())
                .sorted(Comparator.comparing(Piece::prix))
                .toList();
    }

    /**
     * Argent à garder pour les postes suivants : la pièce compatible la moins chère de chacun,
     * ou, si {@code souhaitable}, la moins chère des souhaitables, en tenant compte des pièces déjà réservées.
     */
    private long reserve(List<String> suivants, Map<String, Piece> choisies, Piece candidat, boolean avecGpu,
                         Map<String, List<Piece>> parType, boolean souhaitable) {
        Map<String, Piece> avecCandidat = new LinkedHashMap<>(choisies);
        avecCandidat.put(candidat.type(), candidat);
        long reserve = 0;
        for (String type : suivants) {
            List<Piece> possibles = candidats(type, avecCandidat, avecGpu, parType);
            if (possibles.isEmpty()) {
                return Long.MAX_VALUE / 4;
            }
            Piece moinsChere = souhaitable
                    ? possibles.stream().filter(p -> Adequation.souhaitable(p, avecCandidat)).findFirst().orElse(possibles.getFirst())
                    : possibles.getFirst();
            reserve += moinsChere.centimes();
            if (souhaitable) {
                avecCandidat.put(type, moinsChere);
            }
        }
        return reserve;
    }

    private Map<String, Piece> verifierImposees(List<Piece> imposees) {
        Map<String, Piece> parType = new LinkedHashMap<>();
        for (Piece piece : imposees) {
            Piece doublon = parType.put(piece.type(), piece);
            if (doublon != null) {
                throw new InvalidRequestException("Une seule pièce par catégorie : %s et %s sont deux %s."
                        .formatted(doublon.nom(), piece.nom(), piece.categorie().toLowerCase()));
            }
        }
        List<Piece> deja = new ArrayList<>();
        for (Piece piece : imposees) {
            Compatibilite.probleme(piece, deja).ifPresent(p -> {
                throw new InvalidRequestException("Pièces incompatibles : " + p + ".");
            });
            deja.add(piece);
        }
        return parType;
    }

    private String messageBudgetInsuffisant(long budget, Map<String, Piece> imposees, Map<String, List<Piece>> parType) {
        long minimum = Long.MAX_VALUE;
        for (boolean avecGpu : List.of(false, true)) {
            Map<String, Piece> moinsChere = composer(Long.MAX_VALUE / 4, avecGpu, imposees, parType, true);
            if (moinsChere != null) {
                minimum = Math.min(minimum, total(moinsChere) - total(imposees));
            }
        }
        if (minimum == Long.MAX_VALUE) {
            return "Aucune configuration compatible n'existe avec ces pièces dans notre catalogue.";
        }
        return "Budget insuffisant : il faut au moins %s € pour compléter une configuration compatible."
                .formatted(BigDecimal.valueOf(minimum, 2).toPlainString());
    }

    static long total(Map<String, Piece> pieces) {
        return pieces.values().stream().mapToLong(Piece::centimes).sum();
    }
}
