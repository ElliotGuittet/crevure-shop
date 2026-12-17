package fr.crevure.shop.dtos;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategorieDto {
    private Short id;
    private String code;
    private String label;
    private Boolean required;
    private Integer order;
}
