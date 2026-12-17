package fr.crevure.shop.composant;

import java.math.BigDecimal;

public record ComposantDto(Long id, String categorie, String marque, String nom, BigDecimal prix,
                         String type) {

    static ComposantDto depuis(Composant composant) {
        return new ComposantDto(composant.getId(), composant.getCategorie().getLibelle(),
                composant.getMarque(), composant.getNom(), composant.getPrix(),
                composant.getCategorie().getCode());
    }
}
