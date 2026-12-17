package fr.crevure.shop.conseil;

import java.math.BigDecimal;
import java.util.Set;

public record Piece(
        long id,
        String type,
        String categorie,
        String marque,
        String nom,
        BigDecimal prix,
        String imageUrl,
        String socket,
        Set<String> socketsSupportes,
        String typeMemoire,
        String format,
        Set<String> formatsSupportes,
        Integer longueurGpuMm,
        Integer longueurGpuMaxMm,
        Integer consommationW,
        Integer puissanceW,
        Integer hauteurVentiradMm,
        Integer hauteurVentiradMaxMm,
        boolean graphiqueIntegre,
        String sousType,
        Integer capaciteGo,
        String resume,
        double valeur) {

    public long centimes() {
        return prix.movePointRight(2).longValueExact();
    }
}
