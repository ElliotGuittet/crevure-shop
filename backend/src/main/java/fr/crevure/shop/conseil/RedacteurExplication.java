package fr.crevure.shop.conseil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/** Fait rédiger l'explication par le modèle, à partir de la configuration déjà vérifiée. */
@Component
public class RedacteurExplication {

    private static final Logger LOG = LoggerFactory.getLogger(RedacteurExplication.class);
    private static final long DELAI_MAX_SECONDES = 120;

    private static final String CONSIGNES = """
            Tu es le conseiller de la boutique Crevure Shop. La boutique a déjà choisi et vérifié la configuration \
            ci-dessous : tu ne la modifies pas, tu l'expliques au client.
            Règles :
            - Réponds en français, en un seul paragraphe de 4 à 6 phrases, sans titre ni liste.
            - Cite seulement les pièces, prix et caractéristiques de la fiche. N'invente aucun chiffre.
            - Explique où va l'essentiel du budget et pourquoi, ce que le client peut faire avec ce PC, \
            et un point de compatibilité vérifié.
            """;

    private final ChatClient chatClient;

    public RedacteurExplication(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem(CONSIGNES)
                .defaultOptions(OllamaChatOptions.builder().numPredict(300))
                .build();
    }

    public String expliquer(Collection<Piece> pieces, Set<Long> imposees, BigDecimal budget, BigDecimal total) {
        String fiche = fiche(pieces, imposees, budget, total);
        try {
            String texte = CompletableFuture
                    .supplyAsync(() -> chatClient.prompt().user(fiche).call().content())
                    .get(DELAI_MAX_SECONDES, TimeUnit.SECONDS);
            if (texte != null && !texte.isBlank()) {
                return texte.strip();
            }
        } catch (Exception e) {
            LOG.warn("Explication de l'IA indisponible, texte de secours utilisé : {}", e.toString());
        }
        return explicationDeSecours(pieces, budget, total);
    }

    static String fiche(Collection<Piece> pieces, Set<Long> imposees, BigDecimal budget, BigDecimal total) {
        String lignes = pieces.stream()
                .map(p -> "- %s : %s (%s €)%s%s".formatted(p.categorie(), p.nom(), euros(p.prix()),
                        p.resume().isBlank() ? "" : " : " + p.resume(),
                        imposees.contains(p.id()) ? ", choisie par le client" : ""))
                .collect(Collectors.joining("\n"));
        boolean sansGpu = pieces.stream().noneMatch(p -> p.type().equals(Categories.GPU));
        return """
                Budget du client : %s €
                Prix total de la configuration : %s €
                %s
                Pièces :
                %s
                Compatibilité vérifiée par la boutique : socket du processeur et de la carte mère, type de mémoire, \
                format de la carte mère dans le boîtier, puissance de l'alimentation (%d W nécessaires).
                """.formatted(euros(budget), euros(total),
                sansGpu ? "Pas de carte graphique : l'affichage passe par les graphismes intégrés du processeur." : "",
                lignes, Compatibilite.puissanceNecessaireW(pieces));
    }

    static String explicationDeSecours(Collection<Piece> pieces, BigDecimal budget, BigDecimal total) {
        Piece principale = pieces.stream().max((a, b) -> a.prix().compareTo(b.prix())).orElseThrow();
        boolean sansGpu = pieces.stream().noneMatch(p -> p.type().equals(Categories.GPU));
        return "Cette configuration coûte %s € pour un budget de %s €. La plus grosse part du budget va à la pièce « %s » (%s €). %s Toutes les pièces ont été vérifiées entre elles : socket, type de mémoire, format du boîtier et puissance de l'alimentation."
                .formatted(euros(total), euros(budget), principale.nom(), euros(principale.prix()),
                        sansGpu ? "Il n'y a pas de carte graphique : le processeur gère l'affichage, ce qui suffit pour la bureautique et le multimédia."
                                : "La carte graphique est le poste le plus important pour le jeu.");
    }

    private static String euros(BigDecimal montant) {
        return montant.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }
}
