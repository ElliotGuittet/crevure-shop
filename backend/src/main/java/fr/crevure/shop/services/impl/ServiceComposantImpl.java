package fr.crevure.shop.services.impl;

import fr.crevure.shop.models.entities.Composant;
import fr.crevure.shop.repository.ComposantRepository;
import fr.crevure.shop.services.IServiceComposant;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServiceComposantImpl implements IServiceComposant {

    private final ComposantRepository repository;

    @Override
    public Page<Composant> listerProposables(String type, Pageable pageable) {
        Page<Composant> composants = (type == null || type.isBlank())
                ? repository.findByActifTrueAndPrixIsNotNull(pageable)
                : repository.findByActifTrueAndPrixIsNotNullAndCategorieCode(type, pageable);
        return composants.map(this::chargerCategorie);
    }

    @Override
    public Optional<Composant> trouverProposable(Long id) {
        return repository.findByIdAndActifTrueAndPrixIsNotNull(id).map(this::chargerCategorie);
    }

    /** Charge la catégorie, utile au DTO, avant la fermeture de la transaction. */
    private Composant chargerCategorie(Composant composant) {
        Hibernate.initialize(composant.getCategorie());
        return composant;
    }
}
