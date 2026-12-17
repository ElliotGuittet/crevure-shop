package fr.crevure.shop.services.impl;

import fr.crevure.shop.models.entities.Composant;
import fr.crevure.shop.repository.ComposantRepository;
import fr.crevure.shop.services.IServiceComposant;
import fr.crevure.shop.services.common.ServiceCommunImpl;
import fr.crevure.shop.services.exception.ConflictException;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ServiceComposantImpl extends ServiceCommunImpl<Composant, ComposantRepository> implements IServiceComposant {

    public ServiceComposantImpl(ComposantRepository repository) {
        super(repository);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Composant> listerProposables(String type, Pageable pageable) {
        Page<Composant> composants = (type == null || type.isBlank())
                ? repository.findByActifTrueAndPrixIsNotNull(pageable)
                : repository.findByActifTrueAndPrixIsNotNullAndCategorieCode(type, pageable);
        return composants.map(this::prepareRead);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Composant> trouverProposable(Long id) {
        return repository.findByIdAndActifTrueAndPrixIsNotNull(id).map(this::prepareRead);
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