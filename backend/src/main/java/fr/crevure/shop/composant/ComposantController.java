package fr.crevure.shop.composant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/composants")
public class ComposantController {

    private final ComposantService service;

    public ComposantController(ComposantService service) {
        this.service = service;
    }

    @GetMapping
    public Page<ComposantDto> lireTout(@RequestParam(required = false) String type,
                                      @PageableDefault(size = 50, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.lister(type, pageable);
    }

    @GetMapping("/{id}")
    public ComposantDto lire(@PathVariable Long id) {
        return service.lire(id);
    }
}
