package fr.crevure.shop.composant;

import fr.crevure.shop.composant.commons.AbstractPersistableWithIdSetter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "composant")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Composant extends AbstractPersistableWithIdSetter {

    @Getter
    @Setter
    @NotNull(message = "Le nom du composant est obligatoire")
    @Column(name = "nom", nullable = false, length = 50)
    private String nom;

    @Getter
    @Setter
    @NotNull(message = "Le marque du composant est obligatoire")
    @Column(name = "marque", nullable = false, length = 50)
    private String marque;

    @Getter
    @Setter
    @NotNull(message = "Le prix du composant est obligatoire")
    @PositiveOrZero(message = "Le prix du composant ne peut pas être négatif")
    @Column(name = "prix", nullable = false, length = 10)
    private BigDecimal prix;

    @NotNull(message = "Le statut du composant est obligatoire")
    @Column(name = "isActif", nullable = false)
    private boolean actif;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

}
