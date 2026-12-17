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

    public Page<ComposantDto> lister(String type, Pageable pageable) {
        Page<Composant> composants = (type == null || type.isBlank())
                ? repository.findByActifTrueAndPrixIsNotNull(pageable)
                : repository.findByActifTrueAndPrixIsNotNullAndCategorieCode(type, pageable);
        return composants.map(ComposantDto::depuis);
    }

    public ComposantDto lire(Long id) {
        return repository.findByIdAndActifTrueAndPrixIsNotNull(id)
                .map(ComposantDto::depuis)
                .orElseThrow(() -> new ComposantIntrouvableException(id));
    }
}
