package fr.crevure.shop.conseil.dto;

import java.math.BigDecimal;
import java.util.List;

public record ConseilDto(String reference, BigDecimal budget, List<PieceConseilDto> pieces, BigDecimal prixTotal,
                         String explication) {
}
