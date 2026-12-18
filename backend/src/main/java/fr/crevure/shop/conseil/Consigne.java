package fr.crevure.shop.conseil;

/** Ce que le client demande de changer, tel que le modèle le traduit. */
public record Consigne(Cible cible, Sens sens) {

    public enum Sens {
        MOINS_CHER, PLUS_PUISSANT, INCOMPRIS
    }

    public enum Cible {
        TOUT(null),
        PROCESSEUR(Categories.CPU),
        REFROIDISSEMENT(Categories.VENTIRAD),
        CARTE_MERE(Categories.CARTE_MERE),
        MEMOIRE(Categories.MEMOIRE),
        STOCKAGE(Categories.STOCKAGE),
        CARTE_GRAPHIQUE(Categories.GPU),
        BOITIER(Categories.BOITIER),
        ALIMENTATION(Categories.ALIMENTATION);

        private final String type;

        Cible(String type) {
            this.type = type;
        }

        /** Code de la catégorie, ou {@code null} pour toute la configuration. */
        String type() {
            return type;
        }
    }
}
