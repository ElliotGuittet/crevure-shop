package fr.crevure.shop.models.entities;

import fr.crevure.shop.models.entities.common.AbstractPersistableWithIdSetter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "composant", uniqueConstraints = @UniqueConstraint(name = "composant_categorie_id_nom_key", columnNames = {"categorie_id", "nom"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@EqualsAndHashCode(of = {"categorie", "nom"}, callSuper = false)
@ToString(callSuper = true)
public class Composant extends AbstractPersistableWithIdSetter<Long> {

    @Getter
    @ToString.Exclude
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    @Getter
    @Setter
    @NotBlank(message = "Le nom du composant ne peut pas être null ou vide")
    @Column(name = "nom", nullable = false)
    private String nom;

    @Getter
    @Setter
    @Column(name = "marque", length = 100)
    private String marque;

    @Getter
    @Setter
    @PositiveOrZero(message = "Le prix du composant ne peut pas être négatif")
    @Column(name = "prix", precision = 10, scale = 2)
    private BigDecimal prix;

    @Getter
    @Setter
    @Column(name = "actif", nullable = false)
    private boolean actif;

    @Getter
    @Setter
    @Column(name = "image_url")
    private String imageUrl;
}
