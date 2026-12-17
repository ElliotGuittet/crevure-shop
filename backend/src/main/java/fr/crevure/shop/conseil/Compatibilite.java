package fr.crevure.shop.conseil;

import java.util.Collection;
import java.util.Optional;

import static fr.crevure.shop.conseil.Categories.*;

/** Règles de compatibilité entre pièces. Une valeur inconnue (null) ne bloque pas. */
final class Compatibilite {

    private static final double MARGE_ALIMENTATION = 1.3;
    private static final int RESTE_DU_PC_W = 75;

    private Compatibilite() {
    }

    static Optional<String> probleme(Piece a, Piece b) {
        return regle(a, b).or(() -> regle(b, a));
    }

    static Optional<String> probleme(Piece piece, Collection<Piece> autres) {
        for (Piece autre : autres) {
            Optional<String> p = probleme(piece, autre);
            if (p.isPresent()) {
                return p;
            }
        }
        return alimentation(autres, piece);
    }

    static int puissanceNecessaireW(Collection<Piece> pieces) {
        int conso = pieces.stream()
                .filter(p -> p.type().equals(CPU) || p.type().equals(GPU))
                .mapToInt(p -> p.consommationW() == null ? 0 : p.consommationW())
                .sum();
        return (int) Math.ceil(conso * MARGE_ALIMENTATION) + RESTE_DU_PC_W;
    }

    private static Optional<String> alimentation(Collection<Piece> autres, Piece piece) {
        var toutes = new java.util.ArrayList<>(autres);
        toutes.add(piece);
        return toutes.stream()
                .filter(p -> p.type().equals(ALIMENTATION) && p.puissanceW() != null)
                .findFirst()
                .filter(alim -> alim.puissanceW() < puissanceNecessaireW(toutes))
                .map(alim -> "l'alimentation %s (%d W) est trop faible : il faut au moins %d W"
                        .formatted(alim.nom(), alim.puissanceW(), puissanceNecessaireW(toutes)));
    }

    private static Optional<String> regle(Piece a, Piece b) {
        String ta = a.type();
        String tb = b.type();
        if (ta.equals(CPU) && tb.equals(CARTE_MERE) && differents(a.socket(), b.socket())) {
            return Optional.of("le processeur %s (socket %s) ne va pas sur la carte mère %s (socket %s)"
                    .formatted(a.nom(), a.socket(), b.nom(), b.socket()));
        }
        if (ta.equals(CPU) && tb.equals(VENTIRAD) && a.socket() != null
                && !b.socketsSupportes().isEmpty() && !b.socketsSupportes().contains(a.socket())) {
            return Optional.of("le ventirad %s ne supporte pas le socket %s".formatted(b.nom(), a.socket()));
        }
        if (ta.equals(CARTE_MERE) && tb.equals(MEMOIRE) && differents(a.typeMemoire(), b.typeMemoire())) {
            return Optional.of("la carte mère %s attend de la %s, pas de la %s"
                    .formatted(a.nom(), a.typeMemoire(), b.typeMemoire()));
        }
        if (ta.equals(CARTE_MERE) && tb.equals(BOITIER) && a.format() != null
                && !b.formatsSupportes().isEmpty() && !b.formatsSupportes().contains(a.format())) {
            return Optional.of("le boîtier %s n'accepte pas une carte mère %s".formatted(b.nom(), a.format()));
        }
        if (ta.equals(GPU) && tb.equals(BOITIER) && plusGrand(a.longueurGpuMm(), b.longueurGpuMaxMm())) {
            return Optional.of("la carte graphique %s (%d mm) ne rentre pas dans le boîtier %s (%d mm max)"
                    .formatted(a.nom(), a.longueurGpuMm(), b.nom(), b.longueurGpuMaxMm()));
        }
        if (ta.equals(VENTIRAD) && tb.equals(BOITIER) && plusGrand(a.hauteurVentiradMm(), b.hauteurVentiradMaxMm())) {
            return Optional.of("le ventirad %s (%d mm) est trop haut pour le boîtier %s (%d mm max)"
                    .formatted(a.nom(), a.hauteurVentiradMm(), b.nom(), b.hauteurVentiradMaxMm()));
        }
        return Optional.empty();
    }

    private static boolean differents(String x, String y) {
        return x != null && y != null && !x.equals(y);
    }

    private static boolean plusGrand(Integer x, Integer max) {
        return x != null && max != null && x > max;
    }
}
