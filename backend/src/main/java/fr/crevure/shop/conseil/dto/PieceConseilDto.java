package fr.crevure.shop.conseil.dto;

import fr.crevure.shop.conseil.Piece;

import java.math.BigDecimal;

public record PieceConseilDto(long id, String categorie, String type, String marque, String nom, BigDecimal prix,
                              String imageUrl, String resume, boolean impose) {

    public static PieceConseilDto depuis(Piece p, boolean impose) {
        return new PieceConseilDto(p.id(), p.categorie(), p.type(), p.marque(), p.nom(), p.prix(), p.imageUrl(), p.resume(), impose);
    }
}
