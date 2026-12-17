package fr.crevure.shop.models.entities;

import fr.crevure.shop.models.entities.commons.AbstractPersistableWithIdSetter;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "categorie", uniqueConstraints = @UniqueConstraint(name = "uk___categorie___code", columnNames = {"code"}))
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, of = {"code", "libelle", "obligatoire", "ordre"})
@EqualsAndHashCode(callSuper = false, of = {"code"})
public class Categorie extends AbstractPersistableWithIdSetter<Short> {

    @Getter
    @Setter
    @NotNull(message = "Le code de la catégorie est obligatoire.")
    @NotBlank(message = "Le code de la catégorie ne peut pas être vide.")
    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @Getter
    @Setter
    @NotNull(message = "Le libelle de la catégorie est obligatoire.")
    @NotBlank(message = "Le libelle de la catégorie ne peut pas être vide.")
    @Column(name = "libelle", nullable = false, length = 60)
    private String libelle;

    @Getter
    @Setter
    @NotNull(message = "La catégorie doit être soit obligatoire ou non.")
    @Column(name = "obligatoire", nullable = false)
    private Boolean obligatoire;

    @Getter
    @Setter
    @JdbcTypeCode(SqlTypes.SMALLINT)
    @NotNull(message = "L'ordre d'affichage de la catégorie est obligatoire.")
    @Positive(message = "L'ordre d'affichage doit être strictement positif.")
    @Column(name = "ordre", nullable = false)
    private Integer ordre;
}
