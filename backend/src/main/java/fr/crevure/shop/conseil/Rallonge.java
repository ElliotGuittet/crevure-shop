package fr.crevure.shop.conseil;

import java.util.List;
import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lit dans la phrase du client une hausse de budget. C'est fait en Java : le modèle ne calcule pas.
 * Seules les hausses sont reconnues.
 */
final class Rallonge {

    private static final long BUDGET_MAX_CENTIMES = 100_000_00L;
    private static final String MONTANT = "(\\d{1,3}(?:[ \\u00a0\\u202f]?\\d{3})?)\\s*(?:€|euros?\\b)";

    private static final List<Pattern> AJOUTS = List.of(
            motif("budget[^.,;!?\\d]{0,30}?(?:augment\\p{L}*|mont\\p{L}*)\\s+de\\s+" + MONTANT),
            motif("(?:augment\\p{L}*|mont\\p{L}*)\\s+(?:le|mon)\\s+budget\\s+de\\s+" + MONTANT),
            motif("ajout\\p{L}*\\s+" + MONTANT + "\\s+(?:au|à mon|a mon)\\s+budget"),
            motif("(?:\\bplus|\\+)\\s*" + MONTANT),
            motif(MONTANT + "\\s+(?:de\\s+plus|en\\s+plus|suppl[ée]mentaires?)"));

    private static final Pattern NOUVEAU_TOTAL =
            motif("budget[^.,;!?\\d]{0,30}?(?:passe|monte|est)\\s+(?:maintenant\\s+)?(?:à|a|de)\\s+" + MONTANT);

    private Rallonge() {
    }

    /** Le nouveau budget en centimes, seulement s'il est plus élevé que le budget actuel. */
    static OptionalLong nouveauBudget(String message, long budgetCentimes) {
        for (Pattern ajout : AJOUTS) {
            Matcher m = ajout.matcher(message);
            if (m.find()) {
                return accepter(budgetCentimes + centimes(m.group(1)), budgetCentimes);
            }
        }
        Matcher total = NOUVEAU_TOTAL.matcher(message);
        return total.find() ? accepter(centimes(total.group(1)), budgetCentimes) : OptionalLong.empty();
    }

    private static OptionalLong accepter(long nouveau, long actuel) {
        return nouveau > actuel && nouveau <= BUDGET_MAX_CENTIMES ? OptionalLong.of(nouveau) : OptionalLong.empty();
    }

    private static long centimes(String montant) {
        return Long.parseLong(montant.replaceAll("\\D", "")) * 100;
    }

    private static Pattern motif(String expression) {
        return Pattern.compile(expression, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }
}
