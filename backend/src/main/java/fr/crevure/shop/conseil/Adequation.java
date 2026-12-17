package fr.crevure.shop.conseil;

import java.util.Map;

import static fr.crevure.shop.conseil.Categories.*;

/**
 * Ce qu'on souhaite pour un PC équilibré, au-delà de la simple compatibilité.
 * Le moteur respecte ces souhaits quand le budget le permet, sinon il s'en passe.
 */
final class Adequation {

    static final int MEMOIRE_MIN_GO = 16;
    static final int SSD_MIN_GO = 480;
    static final int ALIMENTATION_MIN_AVEC_GPU_W = 550;
    static final int CPU_GOURMAND_W = 120;
    static final int CPU_MOYEN_W = 88;
    static final int VENTIRAD_TOUR_MM = 140;
    static final int VENTIRAD_BAS_MM = 120;

    private Adequation() {
    }

    static boolean souhaitable(Piece p, Map<String, Piece> choisies) {
        return switch (p.type()) {
            case MEMOIRE -> p.capaciteGo() != null && p.capaciteGo() >= MEMOIRE_MIN_GO;
            case STOCKAGE -> "SSD".equals(p.sousType()) && p.capaciteGo() != null && p.capaciteGo() >= SSD_MIN_GO;
            case ALIMENTATION -> !choisies.containsKey(GPU) || p.puissanceW() == null
                    || p.puissanceW() >= ALIMENTATION_MIN_AVEC_GPU_W;
            case VENTIRAD -> ventiradSuffisant(p, choisies.get(CPU));
            default -> true;
        };
    }

    private static boolean ventiradSuffisant(Piece ventirad, Piece cpu) {
        if (cpu == null || cpu.consommationW() == null || "AIO".equals(ventirad.sousType())) {
            return true;
        }
        Integer h = ventirad.hauteurVentiradMm();
        if (cpu.consommationW() >= CPU_GOURMAND_W) {
            return h != null && h >= VENTIRAD_TOUR_MM;
        }
        if (cpu.consommationW() >= CPU_MOYEN_W) {
            return h != null && h >= VENTIRAD_BAS_MM;
        }
        return true;
    }
}
