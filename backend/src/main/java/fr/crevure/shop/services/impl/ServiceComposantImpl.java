package fr.crevure.shop.services.impl;

import fr.crevure.shop.models.entities.Composant;
import fr.crevure.shop.repository.ComposantRepository;
import fr.crevure.shop.services.IServiceComposant;
import fr.crevure.shop.services.common.ServiceCommunImpl;
import fr.crevure.shop.services.exception.ConflictException;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;

@Service
public class ServiceComposantImpl extends ServiceCommunImpl<Composant, ComposantRepository> implements IServiceComposant {

    public ServiceComposantImpl(ComposantRepository repository) {
        super(repository);
    }

    @Override protected void beforeCreate(Composant e) {
        if (repository.existsByCategorieAndNom(e.getCategorie(), e.getNom()))
            throw new ConflictException("Composant déjà existant dans cette catégorie.");
    }

    @Override protected void beforeUpdate(Composant current, Composant incoming) {
        if (repository.existsByCategorieAndNomAndIdNot(current.getCategorie(), incoming.getNom(), current.getId()))
            throw new ConflictException("Nom déjà utilisé dans cette catégorie.");
    }

    @Override protected void copyFields(Composant current, Composant incoming) {
        current.setNom(incoming.getNom());
        current.setMarque(incoming.getMarque());
        current.setPrix(incoming.getPrix());
        current.setActif(incoming.isActif());
    }

    @Override protected Composant prepareRead(Composant c) {
        Hibernate.initialize(c.getCategorie());
        return c;
    }
}