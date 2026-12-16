package fr.crevure.shop.composant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Une pièce du catalogue.
 * Provisoire : la structure définitive vient du schéma de GUITTET.
 */
@Entity
@Table(name = "composant")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Composant {

    @Id
    private Long id;

    private String type;

    private String marque;

    private String nom;

    /** Prix en dollars, comme dans le dataset. Peut être vide. */
    private BigDecimal prix;
}
