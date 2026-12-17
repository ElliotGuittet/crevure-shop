package fr.crevure.shop.dtos.assemblers;

import fr.crevure.shop.dtos.CategorieDto;
import fr.crevure.shop.models.entities.Categorie;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class CategorieDtoAssembler {

    public CategorieDto toDto(Categorie categorie) {
        return CategorieDto.builder()
                .id(categorie.getId())
                .code(categorie.getCode())
                .label(categorie.getLibelle())
                .required(categorie.getObligatoire())
                .order(categorie.getOrdre())
                .build();
    }

    public Collection<CategorieDto> toDtos(Collection<Categorie> categories) {
        return categories.stream().map(this::toDto).toList();
    }

    public Categorie toEntity(CategorieDto categorieDto) {
        Categorie categorie = new Categorie();
        categorie.setId(categorieDto.getId());
        categorie.setCode(categorieDto.getCode());
        categorie.setLibelle(categorieDto.getLabel());
        categorie.setObligatoire(categorieDto.getRequired());
        categorie.setOrdre(categorieDto.getOrder());
        return categorie;
    }
}
