package fr.crevure.shop.conseil.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * {@code pieces} : la configuration affichée ; {@code imposees} : les pièces choisies par le client ;
 * {@code budget} : le budget total.
 */
public record DemandeAffinage(
        @NotBlank(message = "Écris ce que tu veux changer.")
        @Size(max = 200, message = "200 caractères au maximum.")
        String message,
        @NotNull(message = "Le budget est obligatoire.")
        @Positive(message = "Le budget doit être positif.")
        @DecimalMax(value = "100000", message = "Budget trop élevé.")
        BigDecimal budget,
        @NotEmpty(message = "La configuration est vide.")
        @Size(max = 8, message = "Une seule pièce par catégorie.")
        List<@NotNull Long> pieces,
        List<@NotNull Long> imposees) {

    public List<Long> imposeesOuVide() {
        return imposees == null ? List.of() : imposees;
    }
}
