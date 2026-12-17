package fr.crevure.shop.conseil;

import fr.crevure.shop.services.exceptions.InvalidRequestException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Applique une {@link Consigne} à une configuration, en Java, sans IA et sans dépasser le budget du client.
 * Sur une catégorie, seule cette pièce change. Sur l'ensemble, le moteur recompose autour des pièces imposées.
 */
@Component
class Affineur {

    private static final int BAISSE_VISEE_POURCENT = 85;
    private static final int HAUSSE_VISEE_POURCENT = 135;

    private static final Comparator<Piece> PAR_VALEUR = Comparator.comparingDouble(Piece::valeur)
            .thenComparing(Piece::prix, Comparator.reverseOrder());
    private static final Comparator<Piece> PAR_PRIX = Comparator.comparing(Piece::prix);

    private final MoteurConfiguration moteur;

    Affineur(MoteurConfiguration moteur) {
        this.moteur = moteur;
    }

    Map<String, Piece> affiner(Map<String, Piece> config, Set<Long> imposes, long budget, Consigne consigne,
                               List<Piece> catalogue, boolean budgetAugmente) {
        if (consigne.sens() == Consigne.Sens.INCOMPRIS) {
            throw new InvalidRequestException(
                    "Je sais rendre la configuration moins chère ou plus puissante, en entier ou pièce par pièce.");
        }
        boolean moinsCher = consigne.sens() == Consigne.Sens.MOINS_CHER;
        String type = consigne.cible().type();
        if (type == null) {
            return toutRecomposer(config, imposes, budget, moinsCher, catalogue);
        }
        return changerPiece(config, imposes, budget, moinsCher, type, catalogue, budgetAugmente);
    }

    /** Change la marque du processeur ou la puce de la carte graphique, en gardant les autres marques. */
    Map<String, Piece> changerMarques(Map<String, Piece> config, Set<Long> imposes, long budget,
                                      Map<String, String> demandees, List<Piece> catalogue) {
        Map<String, String> aChanger = new LinkedHashMap<>(demandees);
        aChanger.entrySet().removeIf(e -> config.containsKey(e.getKey())
                && Marques.de(config.get(e.getKey())).equalsIgnoreCase(e.getValue()));
        if (aChanger.isEmpty()) {
            throw new InvalidRequestException("La configuration respecte déjà cette marque.");
        }
        for (String type : aChanger.keySet()) {
            Piece actuelle = config.get(type);
            if (actuelle != null && imposes.contains(actuelle.id())) {
                throw new InvalidRequestException("Tu as choisi toi-même %s : je ne la remplace pas."
                        .formatted(actuelle.nom()));
            }
        }
        Map<String, String> marques = marquesDe(config);
        marques.putAll(aChanger);
        List<Piece> filtre = avecMarques(catalogue, marques);
        if (!aChanger.containsKey(Categories.CPU)) {
            return changerCarteGraphique(config, budget, aChanger.get(Categories.GPU), filtre);
        }
        List<Piece> imposees = config.values().stream().filter(p -> imposes.contains(p.id())).toList();
        // ces pièces ne dépendent pas du processeur : on essaie de les garder
        List<String> independantes = List.of(Categories.GPU, Categories.STOCKAGE, Categories.BOITIER,
                Categories.ALIMENTATION);
        List<Piece> gardees = config.values().stream()
                .filter(p -> imposes.contains(p.id())
                        || independantes.contains(p.type()) && !aChanger.containsKey(p.type()))
                .toList();
        String refus = "Je ne trouve pas de configuration avec ces marques dans ce budget.";
        Map<String, Piece> nouvelle;
        try {
            nouvelle = moteur.composer(budget, gardees, filtre);
        } catch (InvalidRequestException e) {
            try {
                nouvelle = moteur.composer(budget, imposees, filtre);
            } catch (InvalidRequestException impossible) {
                throw new InvalidRequestException(refus);
            }
        }
        if (aChanger.containsKey(Categories.GPU) && !nouvelle.containsKey(Categories.GPU)) {
            throw new InvalidRequestException(refus);
        }
        return nouvelle;
    }

    /** Seule la carte graphique change. */
    private static Map<String, Piece> changerCarteGraphique(Map<String, Piece> config, long budget, String marque,
                                                            List<Piece> filtre) {
        Map<String, Piece> autres = new LinkedHashMap<>(config);
        Piece actuelle = autres.remove(Categories.GPU);
        List<Piece> compatibles = filtre.stream()
                .filter(p -> p.type().equals(Categories.GPU))
                .filter(p -> Compatibilite.probleme(p, autres.values()).isEmpty())
                .toList();
        if (compatibles.isEmpty()) {
            throw new InvalidRequestException(
                    "Aucune carte graphique %s ne convient à tes autres pièces (boîtier, alimentation)."
                            .formatted(marque));
        }
        long disponible = budget - MoteurConfiguration.total(autres);
        List<Piece> abordables = compatibles.stream().filter(p -> p.centimes() <= disponible).toList();
        if (abordables.isEmpty()) {
            long manque = compatibles.stream().mapToLong(Piece::centimes).min().orElseThrow() - disponible;
            throw new InvalidRequestException(
                    "Il manque %s € pour une carte graphique %s. Ajoute du budget ou baisse une autre pièce."
                            .formatted(BigDecimal.valueOf(manque, 2).toPlainString().replace('.', ','), marque));
        }
        long vise = actuelle == null ? Long.MAX_VALUE : actuelle.centimes() * HAUSSE_VISEE_POURCENT / 100;
        Piece choix = abordables.stream().filter(p -> p.centimes() <= vise).max(PAR_VALEUR)
                .orElseGet(() -> abordables.stream().min(PAR_PRIX).orElseThrow());
        Map<String, Piece> nouvelle = new LinkedHashMap<>(config);
        nouvelle.put(Categories.GPU, choix);
        return nouvelle;
    }

    private static Map<String, String> marquesDe(Map<String, Piece> config) {
        Map<String, String> marques = new LinkedHashMap<>();
        for (String type : List.of(Categories.CPU, Categories.GPU)) {
            if (config.containsKey(type)) {
                marques.put(type, Marques.de(config.get(type)));
            }
        }
        return marques;
    }

    private static List<Piece> avecMarques(List<Piece> catalogue, Map<String, String> marques) {
        return catalogue.stream()
                .filter(p -> !marques.containsKey(p.type()) || marques.get(p.type()).isEmpty()
                        || Marques.de(p).equalsIgnoreCase(marques.get(p.type())))
                .toList();
    }

    private Map<String, Piece> toutRecomposer(Map<String, Piece> config, Set<Long> imposes, long budget,
                                              boolean moinsCher, List<Piece> catalogue) {
        List<Piece> imposees = config.values().stream().filter(p -> imposes.contains(p.id())).toList();
        long total = MoteurConfiguration.total(config);
        long cible = moinsCher ? total * BAISSE_VISEE_POURCENT / 100 : budget;
        String refus = moinsCher
                ? "Je ne trouve pas de configuration complète nettement moins chère."
                : "La configuration utilise déjà au mieux ton budget. Cite la pièce à améliorer.";
        Map<String, Piece> nouvelle;
        try {
            nouvelle = moteur.composer(cible, imposees, avecMarques(catalogue, marquesDe(config)));
        } catch (InvalidRequestException e) {
            throw new InvalidRequestException(refus);
        }
        long nouveauTotal = MoteurConfiguration.total(nouvelle);
        if (moinsCher ? nouveauTotal >= total : nouveauTotal <= total) {
            throw new InvalidRequestException(refus);
        }
        return nouvelle;
    }

    private Map<String, Piece> changerPiece(Map<String, Piece> config, Set<Long> imposes, long budget,
                                            boolean moinsCher, String type, List<Piece> catalogue,
                                            boolean budgetAugmente) {
        Piece actuelle = config.get(type);
        if (actuelle != null && imposes.contains(actuelle.id())) {
            throw new InvalidRequestException("Tu as choisi toi-même %s : je ne la remplace pas."
                    .formatted(actuelle.nom()));
        }
        Map<String, Piece> autres = new LinkedHashMap<>(config);
        autres.remove(type);
        boolean sansGpu = !autres.containsKey(Categories.GPU);
        List<Piece> compatibles = catalogue.stream()
                .filter(p -> p.type().equals(type))
                .filter(p -> !(type.equals(Categories.CPU) && sansGpu) || p.graphiqueIntegre())
                .filter(p -> Compatibilite.probleme(p, autres.values()).isEmpty())
                .toList();
        List<Piece> souhaitables = compatibles.stream().filter(p -> Adequation.souhaitable(p, autres)).toList();
        List<Piece> pool = souhaitables.isEmpty() ? compatibles : souhaitables;

        Piece choix = moinsCher
                ? moinsChere(pool, actuelle)
                : plusPuissante(pool, actuelle, budget - MoteurConfiguration.total(autres), budgetAugmente);
        Map<String, Piece> nouvelle = new LinkedHashMap<>(config);
        nouvelle.put(type, choix);
        return nouvelle;
    }

    /** La meilleure pièce nettement moins chère, à défaut la plus proche en prix. */
    private static Piece moinsChere(List<Piece> pool, Piece actuelle) {
        if (actuelle == null) {
            throw new InvalidRequestException("La configuration n'a pas de pièce de cette catégorie.");
        }
        List<Piece> moins = pool.stream().filter(p -> p.centimes() < actuelle.centimes()).toList();
        if (moins.isEmpty()) {
            throw new InvalidRequestException("Je ne trouve pas moins cher qui convienne pour cette pièce.");
        }
        long vise = actuelle.centimes() * BAISSE_VISEE_POURCENT / 100;
        return moins.stream().filter(p -> p.centimes() <= vise).max(PAR_VALEUR)
                .orElseGet(() -> moins.stream().max(PAR_PRIX).orElseThrow());
    }

    /** Une pièce meilleure qui tient dans le budget (la meilleure si le client vient de l'augmenter), sinon un cran au-dessus, à défaut la moins chère des meilleures. */
    private static Piece plusPuissante(List<Piece> pool, Piece actuelle, long disponible, boolean budgetAugmente) {
        List<Piece> meilleures = pool.stream()
                .filter(p -> actuelle == null || p.valeur() > actuelle.valeur())
                .toList();
        if (meilleures.isEmpty()) {
            throw new InvalidRequestException("Je ne trouve pas plus puissant qui convienne pour cette pièce.");
        }
        List<Piece> abordables = meilleures.stream().filter(p -> p.centimes() <= disponible).toList();
        if (abordables.isEmpty()) {
            long manque = meilleures.stream().mapToLong(Piece::centimes).min().orElseThrow() - disponible;
            throw new InvalidRequestException(
                    "Il manque %s € pour cette amélioration. Demande d'abord une autre pièce moins chère."
                            .formatted(BigDecimal.valueOf(manque, 2).toPlainString().replace('.', ',')));
        }
        if (actuelle == null || budgetAugmente) {
            return abordables.stream().max(PAR_VALEUR).orElseThrow();
        }
        long vise = actuelle.centimes() * HAUSSE_VISEE_POURCENT / 100;
        return abordables.stream().filter(p -> p.centimes() <= vise).max(PAR_VALEUR)
                .orElseGet(() -> abordables.stream().min(PAR_PRIX).orElseThrow());
    }
}
