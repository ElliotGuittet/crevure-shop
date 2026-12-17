package fr.crevure.shop.conseil.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

/** {@code budget} : budget total (route budget) ou budget restant (route compléter). */
public record DemandeConseil(
        @NotNull(message = "Le budget est obligatoire.")
        @Positive(message = "Le budget doit être positif.")
        @DecimalMax(value = "20000", message = "Le budget ne peut pas dépasser 20 000 €.")
        BigDecimal budget,
        List<Long> pieces) {

    public List<Long> piecesOuVide() {
        return pieces == null ? List.of() : pieces;
    }
}
