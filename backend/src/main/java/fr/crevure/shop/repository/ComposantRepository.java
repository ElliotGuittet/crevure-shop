package fr.crevure.shop.repository;

import fr.crevure.shop.models.entities.Categorie;
import fr.crevure.shop.models.entities.Composant;
import fr.crevure.shop.repository.common.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ComposantRepository extends BaseRepository<Composant> {
    boolean existsByCategorieAndNom(Categorie categorie, String nom);
    boolean existsByCategorieAndNomAndIdNot(Categorie categorie, String nom, Long id);

    Page<Composant> findByActifTrueAndPrixIsNotNull(Pageable pageable);
    Page<Composant> findByActifTrueAndPrixIsNotNullAndCategorieCode(String code, Pageable pageable);
    Optional<Composant> findByIdAndActifTrueAndPrixIsNotNull(Long id);
}
