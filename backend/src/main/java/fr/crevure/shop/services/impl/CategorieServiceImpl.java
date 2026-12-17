package fr.crevure.shop.services.impl;

import fr.crevure.shop.models.entities.Categorie;
import fr.crevure.shop.repositories.CategorieRepository;
import fr.crevure.shop.services.CategorieService;
import fr.crevure.shop.services.commons.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class CategorieServiceImpl extends ServiceImpl<Categorie, Short, CategorieRepository> implements CategorieService {

    public CategorieServiceImpl(CategorieRepository repository) {
        super(repository);
    }

    @Override
    protected void copyFields(Categorie current, Categorie incoming) {
        current.setCode(incoming.getCode());
        current.setLibelle(incoming.getLibelle());
        current.setObligatoire(incoming.getObligatoire());
        current.setOrdre(incoming.getOrdre());
    }
}
