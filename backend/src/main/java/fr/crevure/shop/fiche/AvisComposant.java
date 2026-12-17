package fr.crevure.shop.fiche;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Fait écrire par le modèle un court avis sur une pièce, à partir de sa fiche.
 * La gamme (entrée, milieu, haut) est calculée en Java d'après le rang du prix dans la catégorie :
 * le modèle ne compare pas les prix lui-même.
 */
@Component
public class AvisComposant {

    private static final Logger LOG = LoggerFactory.getLogger(AvisComposant.class);
    private static final long DELAI_MAX_SECONDES = 60;

    private static final String CONSIGNES = """
            Tu es le vendeur de la boutique Crevure Shop. Tu donnes au client ton avis sur une pièce, \
            à partir de sa fiche.
            Règles :
            - Réponds en français, en 2 ou 3 phrases, sans titre, sans liste, sans formule de politesse.
            - Dis à quel usage et à quel type de PC la pièce convient, et son point fort.
            - Utilise seulement les informations de la fiche. N'invente aucun chiffre ni aucune caractéristique.
            """;

    private record Infos(String nom, String marque, String categorie, BigDecimal prix, String gamme) {
    }

    private final ChatClient chatClient;
    private final JdbcClient jdbc;
    private final FicheComposant fiche;
    private final Map<Long, String> cache = new ConcurrentHashMap<>();

    public AvisComposant(ChatClient.Builder builder, JdbcClient jdbc, FicheComposant fiche) {
        this.chatClient = builder
                .defaultSystem(CONSIGNES)
                .defaultOptions(OllamaChatOptions.builder().numPredict(120))
                .build();
        this.jdbc = jdbc;
        this.fiche = fiche;
    }

    public Optional<AvisIa> avis(long id) {
        String connu = cache.get(id);
        if (connu != null) {
            return Optional.of(new AvisIa(connu, true));
        }
        Optional<Infos> infos = infos(id);
        Optional<List<Caracteristique>> caracteristiques = fiche.caracteristiques(id);
        if (infos.isEmpty() || caracteristiques.isEmpty()) {
            return Optional.empty();
        }
        String demande = demande(infos.get(), caracteristiques.get());
        try {
            String texte = CompletableFuture
                    .supplyAsync(() -> chatClient.prompt().user(demande).call().content())
                    .get(DELAI_MAX_SECONDES, TimeUnit.SECONDS);
            if (texte != null && !texte.isBlank()) {
                cache.put(id, texte.strip());
                return Optional.of(new AvisIa(texte.strip(), true));
            }
        } catch (Exception e) {
            LOG.warn("Avis de l'IA indisponible pour la pièce {}, texte de secours utilisé : {}", id, e.toString());
        }
        return Optional.of(new AvisIa(secours(infos.get()), false));
    }

    private Optional<Infos> infos(long id) {
        return jdbc.sql("""
                        SELECT nom, marque, libelle, prix, rang FROM (
                            SELECT c.id, c.nom, c.marque, cat.libelle, c.prix,
                                   percent_rank() OVER (PARTITION BY c.categorie_id ORDER BY c.prix) AS rang
                            FROM composant c JOIN categorie cat ON cat.id = c.categorie_id
                            WHERE c.actif AND c.prix IS NOT NULL
                        ) p WHERE p.id = :id
                        """)
                .param("id", id)
                .query((rs, i) -> new Infos(rs.getString("nom"), rs.getString("marque"), rs.getString("libelle"),
                        rs.getBigDecimal("prix"), gamme(rs.getDouble("rang"))))
                .optional();
    }

    static String gamme(double rang) {
        if (rang < 1.0 / 3) {
            return "entrée de gamme";
        }
        return rang < 2.0 / 3 ? "milieu de gamme" : "haut de gamme";
    }

    static String demande(Infos infos, List<Caracteristique> caracteristiques) {
        String lignes = caracteristiques.stream()
                .filter(c -> !c.libelle().equals("Prix relevé le"))
                .map(c -> "- " + c.libelle() + " : " + c.valeur())
                .collect(Collectors.joining("\n"));
        return """
                Pièce : %s (%s)
                Catégorie : %s
                Prix : %s €, %s pour cette catégorie dans notre catalogue
                Caractéristiques :
                %s
                """.formatted(infos.nom(), infos.marque(), infos.categorie(), euros(infos.prix()), infos.gamme(), lignes);
    }

    private static String secours(Infos infos) {
        return "%s est une pièce %s de la catégorie %s, à %s €. Ses caractéristiques complètes sont détaillées ci-dessous."
                .formatted(infos.nom(), infos.gamme(), infos.categorie().toLowerCase(), euros(infos.prix()));
    }

    private static String euros(BigDecimal montant) {
        return montant.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }
}
