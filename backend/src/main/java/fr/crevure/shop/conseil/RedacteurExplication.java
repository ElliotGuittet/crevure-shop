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
            ci-dessous. Écris un petit mot au client.
            Règles :
            - Réponds en français, en 2 phrases courtes, sans titre, sans liste et sans mise en forme.
            - Première phrase : à quoi ce PC peut servir. Deuxième phrase : son point fort.
            - Ne cite aucun prix. N'invente aucune pièce ni aucune caractéristique.
            """;

    private final ChatClient chatClient;

    public RedacteurExplication(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem(CONSIGNES)
                .defaultOptions(OllamaChatOptions.builder().numPredict(100))
                .build();
    }

    public String expliquer(Collection<Piece> pieces, Set<Long> imposees, BigDecimal budget, BigDecimal total) {
        String fiche = fiche(pieces, imposees, budget, total);
        try {
            String texte = CompletableFuture
                    .supplyAsync(() -> chatClient.prompt().user(fiche).call().content())
                    .get(DELAI_MAX_SECONDES, TimeUnit.SECONDS);
            if (texte != null && !texte.isBlank()) {
                return texte.replace("**", "").strip();
            }
        } catch (Exception e) {
            LOG.warn("Explication de l'IA indisponible, texte de secours utilisé : {}", e.toString());
        }
        return explicationDeSecours(pieces);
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

    static String explicationDeSecours(Collection<Piece> pieces) {
        return pieces.stream().filter(p -> p.type().equals(Categories.GPU)).findFirst()
                .map(gpu -> "Ce PC est taillé pour le jeu et la création. Son point fort est sa carte graphique, la %s."
                        .formatted(gpu.nom()))
                .orElse("Ce PC convient à la bureautique et au multimédia. Son point fort est de se passer de carte graphique, grâce aux graphismes intégrés au processeur.");
    }

    private static String euros(BigDecimal montant) {
        return montant.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }
}
