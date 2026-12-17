package fr.crevure.shop.composant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ComposantService {

    private final ComposantRepository repository;

    public ComposantService(ComposantRepository repository) {
        this.repository = repository;
    }

    public Page<ComposantDto> lister(Pageable pageable) {
        return repository.findByActifTrueAndPrixIsNotNull(pageable).map(ComposantDto::depuis);
    }
}
