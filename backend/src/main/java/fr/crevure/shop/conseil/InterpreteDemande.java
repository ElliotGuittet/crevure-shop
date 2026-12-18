package fr.crevure.shop.conseil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Fait traduire par le modèle la phrase du client en une {@link Consigne}. Le modèle ne choisit ni pièce ni prix.
 * La session memory garde les demandes précédentes d'une même configuration, pour comprendre « encore moins cher ».
 */
@Component
public class InterpreteDemande {

    private static final Logger LOG = LoggerFactory.getLogger(InterpreteDemande.class);
    private static final long DELAI_MAX_SECONDES = 90;

    private static final String CONSIGNES = """
            Un client veut modifier la configuration de PC qu'on lui a proposée. Traduis sa dernière phrase.
            cible : la catégorie de pièce citée, ou TOUT s'il parle de l'ensemble du PC.
            sens : MOINS_CHER s'il veut payer moins, PLUS_PUISSANT s'il veut mieux, plus rapide ou plus de capacité, \
            INCOMPRIS pour toute autre demande (couleur, bruit, marque, question, hors sujet).
            Si sa phrase fait suite aux précédentes (« encore », « pareil pour »), reprends ce qu'il ne répète pas.
            Exemples :
            « c'est trop cher » : TOUT, MOINS_CHER
            « je veux plus de RAM » : MEMOIRE, PLUS_PUISSANT
            « un processeur meilleur marché » : PROCESSEUR, MOINS_CHER
            « mon budget augmente, je veux une meilleure carte graphique » : CARTE_GRAPHIQUE, PLUS_PUISSANT
            « tu peux la mettre en rose ? » : TOUT, INCOMPRIS
            « je la veux plus silencieuse » : TOUT, INCOMPRIS
            """;

    private final ChatClient chatClient;

    public InterpreteDemande(ChatClient.Builder builder, SessionService sessions) {
        this.chatClient = builder
                .defaultSystem(CONSIGNES)
                .defaultOptions(OllamaChatOptions.builder().temperature(0.0).numPredict(60))
                .defaultAdvisors(SessionAdvisors.builder(sessions)
                        .compaction(new TurnCountTrigger(6), WindowCompactionStrategy.builder().lastTurns(4).build())
                        .build())
                .build();
    }

    public Consigne interpreter(String reference, String message) {
        try {
            Consigne consigne = CompletableFuture
                    .supplyAsync(() -> chatClient.prompt()
                            .user(message)
                            .advisors(SessionAdvisors.session(reference))
                            .call()
                            .entity(Consigne.class, spec -> spec.useProviderStructuredOutput()))
                    .get(DELAI_MAX_SECONDES, TimeUnit.SECONDS);
            if (consigne != null && consigne.cible() != null && consigne.sens() != null) {
                return consigne;
            }
            LOG.warn("Réponse de l'IA incomplète : {}", consigne);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            LOG.warn("Interprétation par l'IA indisponible : {}", e.toString());
        }
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "L'IA n'a pas répondu à temps. Réessaie dans un instant.");
    }
}
