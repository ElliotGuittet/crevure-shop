package fr.crevure.shop.dtos;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComposantDto {
    private Long id;
    private String categorie;
    private String type;
    private String marque;
    private String nom;
    private BigDecimal prix;
    private String imageUrl;
}
