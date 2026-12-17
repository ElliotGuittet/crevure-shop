package fr.crevure.shop.repository;

import fr.crevure.shop.models.entities.Categorie;
import fr.crevure.shop.models.entities.Composant;
import fr.crevure.shop.repository.common.BaseRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComposantRepository extends BaseRepository<Composant> {
    boolean existsByCategorieAndNom(Categorie categorie, String nom);
    boolean existsByCategorieAndNomAndIdNot(Categorie categorie, String nom, Long id);
}