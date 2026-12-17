package fr.crevure.shop.conseil;

import java.util.List;

final class Categories {

    static final String CPU = "cpu";
    static final String VENTIRAD = "cpu-cooler";
    static final String CARTE_MERE = "motherboard";
    static final String MEMOIRE = "memory";
    static final String STOCKAGE = "internal-hard-drive";
    static final String GPU = "video-card";
    static final String BOITIER = "case";
    static final String ALIMENTATION = "power-supply";

    static final List<String> TOUTES = List.of(CPU, VENTIRAD, CARTE_MERE, MEMOIRE, STOCKAGE, GPU, BOITIER, ALIMENTATION);

    private Categories() {
    }
}
