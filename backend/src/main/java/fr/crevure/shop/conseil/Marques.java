package fr.crevure.shop.conseil;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lit dans la phrase du client la marque voulue pour le processeur (Intel ou AMD) et pour la puce de la carte
 * graphique (Nvidia ou AMD). C'est fait en Java, sans le modèle.
 */
final class Marques {

    private static final Pattern MORCEAUX = Pattern.compile("\\bet\\b|\\bmais\\b|[,;.!?]", Pattern.CASE_INSENSITIVE);
    private static final Pattern MARQUE = Pattern.compile("\\b(intel|amd|nvidia|nvdia|geforce|radeon)\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern REFUS = Pattern.compile(
            "\\b(pas|sans)\\s+(?:(?:de|un|une|du)\\s+|d['’])?(?:(?:processeur|carte graphique|carte)\\s+)?$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern CARTE_GRAPHIQUE = Pattern.compile("carte (graphique|vid[ée]o)|\\bgpu\\b",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern PROCESSEUR = Pattern.compile("processeur|\\bcpu\\b", Pattern.CASE_INSENSITIVE);

    private Marques() {
    }

    /** Marque voulue par code de catégorie ; vide si la phrase n'en demande pas. */
    static Map<String, String> demandees(String message) {
        Map<String, String> voulues = new LinkedHashMap<>();
        Map<String, String> refusees = new LinkedHashMap<>();
        String sujet = null;
        for (String morceau : MORCEAUX.split(message)) {
            if (CARTE_GRAPHIQUE.matcher(morceau).find()) {
                sujet = Categories.GPU;
            } else if (PROCESSEUR.matcher(morceau).find()) {
                sujet = Categories.CPU;
            }
            Matcher m = MARQUE.matcher(morceau);
            while (m.find()) {
                String mot = m.group(1).toLowerCase();
                String marque = mot.equals("intel") ? "Intel" : mot.equals("amd") || mot.equals("radeon") ? "AMD" : "Nvidia";
                boolean puceSeule = !mot.equals("intel") && !mot.equals("amd");
                String type = puceSeule ? Categories.GPU : sujet != null ? sujet : Categories.CPU;
                boolean refus = REFUS.matcher(morceau.substring(0, m.start())).find();
                (refus ? refusees : voulues).put(type, marque);
            }
        }
        // « pas d'AMD » sans autre précision : il reste l'autre marque
        refusees.forEach((type, marque) -> voulues.putIfAbsent(type, autre(type, marque)));
        return voulues;
    }

    private static String autre(String type, String marque) {
        String concurrent = type.equals(Categories.CPU) ? "Intel" : "Nvidia";
        return marque.equals("AMD") ? concurrent : "AMD";
    }

    /** Marque du processeur, ou fabricant de la puce graphique : en base, la marque d'une carte est son assembleur. */
    static String de(Piece piece) {
        if (!piece.type().equals(Categories.GPU)) {
            return piece.marque();
        }
        String nom = piece.nom().toLowerCase();
        return nom.contains("radeon") ? "AMD" : nom.contains("geforce") ? "Nvidia" : "";
    }
}
