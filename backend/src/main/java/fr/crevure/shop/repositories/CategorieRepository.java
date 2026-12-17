package fr.crevure.shop.repositories;

import fr.crevure.shop.models.entities.Categorie;
import fr.crevure.shop.repositories.commons.BaseRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategorieRepository extends BaseRepository<Categorie, Short> {
}
