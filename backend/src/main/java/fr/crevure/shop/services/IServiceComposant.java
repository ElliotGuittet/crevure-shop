package fr.crevure.shop.services;

import fr.crevure.shop.models.entities.Composant;
import fr.crevure.shop.services.common.IServiceCommun;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface IServiceComposant extends IServiceCommun<Composant, Long> {

    /** Pièces proposables (actives, avec un prix), filtrées par code de catégorie si le type est renseigné. */
    Page<Composant> listerProposables(String type, Pageable pageable);

    /** Pièce proposable, ou vide si elle est introuvable, inactive ou sans prix. */
    Optional<Composant> trouverProposable(Long id);
}
