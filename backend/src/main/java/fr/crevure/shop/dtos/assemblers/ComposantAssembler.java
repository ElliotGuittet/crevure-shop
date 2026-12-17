package fr.crevure.shop.dtos.assemblers;

import fr.crevure.shop.dtos.ComposantDto;
import fr.crevure.shop.models.entities.Composant;
import org.springframework.stereotype.Component;

@Component
public class ComposantAssembler {

    public ComposantDto toDto(Composant composant) {
        return ComposantDto.builder()
                .id(composant.getId())
                .categorie(composant.getCategorie().getLibelle())
                .type(composant.getCategorie().getCode())
                .marque(composant.getMarque())
                .nom(composant.getNom())
                .prix(composant.getPrix())
                .imageUrl(composant.getImageUrl())
                .build();
    }
}
