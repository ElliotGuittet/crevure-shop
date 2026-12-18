package fr.crevure.shop.conseil;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lit dans la phrase du client le type de refroidissement voulu : « AIO » (watercooling) ou « Air » (ventirad).
 * C'est fait en Java : le modèle ne fait pas la différence.
 */
final class Refroidissement {

    private static final Pattern DEMANDE = Pattern.compile(
            "(?<eau>wat[a-z]*[ -]?coo?l[a-z]*|refroidissement (?:à |a |par )?(?:eau|liquide)|\\baio\\b)"
                    + "|(?<air>ventirad|refroidissement (?:à |a |par )air)",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern REFUS = Pattern.compile("\\b(pas|sans|plus)\\s+(?:(?:de|un|une|du)\\s+|d['’])?$",
            Pattern.CASE_INSENSITIVE);

    private Refroidissement() {
    }

    static Optional<String> demande(String message) {
        Matcher m = DEMANDE.matcher(message);
        String refuse = null;
        while (m.find()) {
            String type = m.group("eau") != null ? "AIO" : "Air";
            if (!REFUS.matcher(message.substring(0, m.start())).find()) {
                return Optional.of(type);
            }
            refuse = type;
        }
        // « pas de watercooling » : il reste l'autre type
        return Optional.ofNullable(refuse).map(t -> t.equals("AIO") ? "Air" : "AIO");
    }
}
