package fr.crevure.shop.conseil.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/** La configuration affichée, pour que l'IA réécrive son mot après un changement. */
public record DemandeMot(
        @NotNull(message = "Le budget est obligatoire.")
        @Positive(message = "Le budget doit être positif.")
        BigDecimal budget,
        @NotEmpty(message = "La configuration est vide.")
        @Size(max = 8, message = "Une seule pièce par catégorie.")
        List<@NotNull Long> pieces,
        List<@NotNull Long> imposees) {
}
