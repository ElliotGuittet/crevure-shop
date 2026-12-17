package fr.crevure.shop.conseil;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Component
public class CatalogueConseil {

    private static final String REQUETE = """
            SELECT c.id, cat.code, cat.libelle, c.marque, c.nom, c.prix, c.image_url,
                   c.compat_socket, c.compat_sockets_supportes, c.compat_type_memoire,
                   c.compat_format, c.compat_formats_supportes,
                   c.compat_longueur_gpu_mm, c.compat_longueur_gpu_max_mm,
                   c.compat_consommation_w, c.compat_puissance_w,
                   round((c.specs->>'height')::numeric)::int AS hauteur_ventirad,
                   round((c.specs->>'max_cooler_height')::numeric)::int AS hauteur_ventirad_max,
                   c.specs->>'graphics' AS graphique,
                   c.specs->>'core_count' AS coeurs, c.specs->>'boost_clock' AS boost,
                   c.specs->>'capacity' AS capacite, c.specs->>'type' AS sous_type,
                   c.specs->>'memory' AS vram, c.specs->>'efficiency' AS rendement,
                   c.specs->'speed'->>1 AS vitesse, c.specs->>'interface' AS interface
            FROM composant c
            JOIN categorie cat ON cat.id = c.categorie_id
            WHERE c.actif AND c.prix IS NOT NULL
            """;

    private final JdbcClient jdbc;

    public CatalogueConseil(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Piece> pieces() {
        return jdbc.sql(REQUETE).query((rs, i) -> lire(rs)).list();
    }

    private static Piece lire(ResultSet rs) throws SQLException {
        String type = rs.getString("code");
        String graphique = rs.getString("graphique");
        return new Piece(
                rs.getLong("id"), type, rs.getString("libelle"), rs.getString("marque"), rs.getString("nom"),
                rs.getBigDecimal("prix"), rs.getString("image_url"),
                rs.getString("compat_socket"), ensemble(rs.getArray("compat_sockets_supportes")),
                rs.getString("compat_type_memoire"),
                rs.getString("compat_format"), ensemble(rs.getArray("compat_formats_supportes")),
                entier(rs, "compat_longueur_gpu_mm"), entier(rs, "compat_longueur_gpu_max_mm"),
                entier(rs, "compat_consommation_w"), entier(rs, "compat_puissance_w"),
                entier(rs, "hauteur_ventirad"), entier(rs, "hauteur_ventirad_max"),
                graphique != null && !graphique.isBlank(),
                rs.getString("sous_type"), capacite(type, rs),
                resume(type, rs, graphique),
                valeur(type, rs));
    }

    private static String resume(String type, ResultSet rs, String graphique) throws SQLException {
        return switch (type) {
            case Categories.CPU -> "%s cœurs, jusqu'à %s GHz, socket %s%s".formatted(
                    rs.getString("coeurs"), rs.getString("boost"), rs.getString("compat_socket"),
                    graphique != null ? ", graphismes intégrés" : "");
            case Categories.CARTE_MERE -> "socket %s, %s, format %s".formatted(
                    rs.getString("compat_socket"), rs.getString("compat_type_memoire"), rs.getString("compat_format"));
            case Categories.MEMOIRE -> "%s Go %s".formatted(rs.getString("capacite"), rs.getString("compat_type_memoire"));
            case Categories.STOCKAGE -> "%s Go, %s".formatted(rs.getString("capacite"), rs.getString("sous_type"));
            case Categories.GPU -> "%s Go de mémoire vidéo".formatted(rs.getString("vram"));
            case Categories.ALIMENTATION -> rs.getString("rendement") == null
                    ? rs.getString("compat_puissance_w") + " W"
                    : "%s W, %s".formatted(rs.getString("compat_puissance_w"), rs.getString("rendement"));
            case Categories.BOITIER -> "formats " + String.join(", ", ensemble(rs.getArray("compat_formats_supportes")));
            default -> "";
        };
    }

    /**
     * Ce qu'on cherche à maximiser dans une catégorie, à budget donné.
     * Mémoire et stockage : la capacité, pas le prix. Alimentation : le rendement. Sinon le prix sert de gamme.
     */
    private static double valeur(String type, ResultSet rs) throws SQLException {
        return switch (type) {
            case Categories.MEMOIRE -> nombre(rs, "capacite") * 100_000 + nombre(rs, "vitesse");
            case Categories.STOCKAGE -> nombre(rs, "capacite") * facteurStockage(rs);
            case Categories.ALIMENTATION -> rangRendement(rs.getString("rendement"));
            default -> rs.getBigDecimal("prix").doubleValue();
        };
    }

    private static double facteurStockage(ResultSet rs) throws SQLException {
        if ("HDD".equals(rs.getString("sous_type"))) {
            return 0.1;
        }
        return String.valueOf(rs.getString("interface")).contains("NVMe") ? 1.3 : 1;
    }

    private static Integer capacite(String type, ResultSet rs) throws SQLException {
        if (!type.equals(Categories.MEMOIRE) && !type.equals(Categories.STOCKAGE)) {
            return null;
        }
        double go = nombre(rs, "capacite");
        return go > 0 ? (int) go : null;
    }

    private static int rangRendement(String rendement) {
        if (rendement == null) {
            return 0;
        }
        String r = rendement.toLowerCase();
        if (r.contains("titanium")) return 5;
        if (r.contains("platinum")) return 4;
        if (r.contains("gold")) return 3;
        if (r.contains("silver")) return 2;
        if (r.contains("bronze")) return 1;
        return 0;
    }

    private static double nombre(ResultSet rs, String colonne) throws SQLException {
        String texte = rs.getString(colonne);
        try {
            return texte == null ? 0 : Double.parseDouble(texte);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static Integer entier(ResultSet rs, String colonne) throws SQLException {
        int valeur = rs.getInt(colonne);
        return rs.wasNull() ? null : valeur;
    }

    private static Set<String> ensemble(Array tableau) throws SQLException {
        return tableau == null ? Set.of() : Set.copyOf(Arrays.asList((String[]) tableau.getArray()));
    }
}
