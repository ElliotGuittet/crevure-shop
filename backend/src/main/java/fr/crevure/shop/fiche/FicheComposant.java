package fr.crevure.shop.fiche;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.sql.Array;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/** Caractéristiques lisibles d'une pièce, tirées de `specs` et des colonnes de compatibilité. */
@Component
public class FicheComposant {

    private record Ligne(String cle, String libelle, Function<String, String> format) {
    }

    private static final Map<String, List<Ligne>> PAR_TYPE = Map.of(
            "cpu", List.of(
                    new Ligne("socket", "Socket", v -> v),
                    new Ligne("core_count", "Cœurs", v -> v),
                    new Ligne("core_clock", "Fréquence de base", v -> v + " GHz"),
                    new Ligne("boost_clock", "Fréquence boost", v -> v + " GHz"),
                    new Ligne("tdp", "TDP", v -> v + " W"),
                    new Ligne("microarchitecture", "Architecture", v -> v),
                    new Ligne("graphics", "Graphismes intégrés", v -> v)),
            "cpu-cooler", List.of(
                    new Ligne("type", "Type", v -> v.equals("AIO") ? "Watercooling tout-en-un" : "Ventirad à air"),
                    new Ligne("size", "Radiateur", v -> v + " mm"),
                    new Ligne("height", "Hauteur", v -> v + " mm"),
                    new Ligne("sockets", "Sockets compatibles", v -> v)),
            "motherboard", List.of(
                    new Ligne("socket", "Socket", v -> v),
                    new Ligne("chipset", "Chipset", v -> v),
                    new Ligne("form_factor", "Format", v -> v),
                    new Ligne("type_memoire", "Mémoire", v -> v),
                    new Ligne("memory_slots", "Emplacements mémoire", v -> v),
                    new Ligne("max_memory", "Mémoire maximale", v -> v + " Go")),
            "memory", List.of(
                    new Ligne("capacity", "Capacité", v -> v + " Go"),
                    new Ligne("modules", "Barrettes", v -> barrettes(v)),
                    new Ligne("type_memoire", "Type", v -> v),
                    new Ligne("speed", "Fréquence", v -> second(v) + " MHz"),
                    new Ligne("cas_latency", "Latence CAS", v -> "CL" + v)),
            "internal-hard-drive", List.of(
                    new Ligne("type", "Type", v -> v),
                    new Ligne("capacity", "Capacité", FicheComposant::capacite),
                    new Ligne("interface", "Interface", v -> v),
                    new Ligne("form_factor", "Format", v -> v)),
            "video-card", List.of(
                    new Ligne("chipset", "Puce graphique", v -> v),
                    new Ligne("memory", "Mémoire vidéo", v -> v + " Go"),
                    new Ligne("memory_type", "Type de mémoire", v -> v),
                    new Ligne("core_clock", "Fréquence de base", v -> v + " MHz"),
                    new Ligne("boost_clock", "Fréquence boost", v -> v + " MHz"),
                    new Ligne("length", "Longueur", v -> v + " mm"),
                    new Ligne("consommation", "Consommation", v -> v + " W")),
            "case", List.of(
                    new Ligne("type", "Type", v -> v),
                    new Ligne("formats", "Cartes mères acceptées", v -> v),
                    new Ligne("gpu_max", "Carte graphique max", v -> v + " mm"),
                    new Ligne("max_cooler_height", "Ventirad max", v -> v + " mm"),
                    new Ligne("volume", "Volume", v -> v + " L"),
                    new Ligne("color", "Couleur", v -> v)),
            "power-supply", List.of(
                    new Ligne("wattage", "Puissance", v -> v + " W"),
                    new Ligne("efficiency", "Certification", v -> v),
                    new Ligne("modular", "Modulaire", FicheComposant::modulaire),
                    new Ligne("type", "Format", v -> v)));

    private final JdbcClient jdbc;

    public FicheComposant(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<List<Caracteristique>> caracteristiques(long id) {
        return jdbc.sql("""
                        SELECT cat.code, c.specs::text IS NOT NULL AS a_specs,
                               c.compat_socket, c.compat_sockets_supportes, c.compat_type_memoire,
                               c.compat_formats_supportes, c.compat_longueur_gpu_max_mm, c.compat_consommation_w,
                               c.specs->>'prix_releve_le' AS releve
                        FROM composant c JOIN categorie cat ON cat.id = c.categorie_id
                        WHERE c.id = :id AND c.actif
                        """)
                .param("id", id)
                .query((rs, i) -> {
                    Map<String, String> valeurs = new HashMap<>(specs(id));
                    mettre(valeurs, "socket", rs.getString("compat_socket"));
                    mettre(valeurs, "sockets", liste(rs.getArray("compat_sockets_supportes")));
                    mettre(valeurs, "type_memoire", rs.getString("compat_type_memoire"));
                    mettre(valeurs, "formats", liste(rs.getArray("compat_formats_supportes")));
                    mettre(valeurs, "gpu_max", rs.getString("compat_longueur_gpu_max_mm"));
                    mettre(valeurs, "consommation", rs.getString("compat_consommation_w"));
                    List<Caracteristique> fiche = new ArrayList<>();
                    for (Ligne ligne : PAR_TYPE.getOrDefault(rs.getString("code"), List.of())) {
                        String brut = valeurs.get(ligne.cle());
                        if (brut != null && !brut.isBlank() && !brut.equals("null")) {
                            fiche.add(new Caracteristique(ligne.libelle(), ligne.format().apply(brut)));
                        }
                    }
                    if (rs.getString("releve") != null) {
                        fiche.add(new Caracteristique("Prix relevé le", java.time.LocalDate.parse(rs.getString("releve"))
                                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
                    }
                    return fiche;
                })
                .optional();
    }

    private Map<String, String> specs(long id) {
        Map<String, String> valeurs = new HashMap<>();
        jdbc.sql("SELECT e.key, e.value FROM composant c, jsonb_each_text(c.specs) e WHERE c.id = :id")
                .param("id", id)
                .query(rs -> {
                    valeurs.put(rs.getString("key"), rs.getString("value"));
                });
        return valeurs;
    }

    private static void mettre(Map<String, String> valeurs, String cle, String valeur) {
        if (valeur != null && !valeur.isBlank()) {
            valeurs.put(cle, valeur);
        }
    }

    private static String liste(Array tableau) throws SQLException {
        return tableau == null ? null : String.join(", ", Arrays.asList((String[]) tableau.getArray()));
    }

    private static String[] nombres(String tableauJson) {
        return tableauJson.replaceAll("[\\[\\]\\s]", "").split(",");
    }

    private static String second(String tableauJson) {
        String[] n = nombres(tableauJson);
        return n.length > 1 ? n[1] : n[0];
    }

    private static String barrettes(String tableauJson) {
        String[] n = nombres(tableauJson);
        return n.length > 1 ? n[0] + " × " + n[1] + " Go" : tableauJson;
    }

    private static String capacite(String go) {
        double v = Double.parseDouble(go);
        return v >= 1000 ? (v % 1000 == 0 ? String.valueOf((long) v / 1000) : String.valueOf(v / 1000)) + " To" : go + " Go";
    }

    private static String modulaire(String v) {
        return switch (v.toLowerCase()) {
            case "full", "true" -> "Oui";
            case "semi" -> "Semi-modulaire";
            default -> "Non";
        };
    }
}
