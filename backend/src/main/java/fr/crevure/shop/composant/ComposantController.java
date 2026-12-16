package fr.crevure.shop.composant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/composants")
public class ComposantController {

    private final ComposantRepository repository;

    public ComposantController(ComposantRepository repository) {
        this.repository = repository;
    }

    /** Toutes les pièces, page par page : GET /api/composants?page=0&size=50 */
    @GetMapping
    public Page<Composant> lireTout(@PageableDefault(size = 50, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return repository.findAll(pageable);
    }
}
