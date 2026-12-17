package fr.crevure.shop.repository;

import fr.crevure.shop.models.entities.Composant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ComposantRepository extends JpaRepository<Composant, Long> {

    Page<Composant> findByActifTrueAndPrixIsNotNull(Pageable pageable);

    Page<Composant> findByActifTrueAndPrixIsNotNullAndCategorieCode(String code, Pageable pageable);

    Optional<Composant> findByIdAndActifTrueAndPrixIsNotNull(Long id);
}
