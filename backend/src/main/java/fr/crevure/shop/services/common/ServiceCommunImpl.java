package fr.crevure.shop.services.common;

import fr.crevure.shop.models.entities.common.AbstractPersistableWithIdSetter;
import fr.crevure.shop.repository.common.BaseRepository;
import fr.crevure.shop.services.exception.ConflictException;
import fr.crevure.shop.services.exception.InvalidRequestException;
import fr.crevure.shop.services.exception.ResourceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Transactional
public abstract class ServiceCommunImpl<T extends AbstractPersistableWithIdSetter<Long>, R extends BaseRepository<T>> implements IServiceCommun<T, Long> {
    protected final R repository;
    @Autowired private Validator validator;
    protected ServiceCommunImpl(R repository) { this.repository = repository; }

    protected void validate(T entity) {
        var violations = validator.validate(entity);
        if (!violations.isEmpty()) throw new ConstraintViolationException(violations);
    }
    protected T locked(Long id) {
        return repository.findForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Ressource introuvable : " + id));
    }

    protected void beforeCreate(T entity) {}
    protected void beforeDelete(T entity) {}
    protected void beforeUpdate(T current, T incoming) {}
    protected abstract void copyFields(T current, T incoming);

    /** Initialise les relations utiles au DTO avant la fermeture de la transaction. */
    protected T prepareRead(T entity) {
        return entity;
    }

    @Override public T create(T entity) {
        if (entity.getId() != null || entity.getVersion() != null)
            throw new InvalidRequestException("Id et version doivent être absents à la création.");
        validate(entity);
        beforeCreate(entity);
        return prepareRead(repository.saveAndFlush(entity));
    }
    @Override public Collection<T> saveAll(Collection<T> entities) {
        List<T> result = new ArrayList<>();
        for (T entity : entities) result.add(create(entity));
        return result;
    }
    @Override public T update(T entity) {
        if (entity.getId() == null) throw new InvalidRequestException("Identifiant obligatoire.");
        T current = locked(entity.getId());
        if (entity.getVersion() == null) throw new InvalidRequestException("Version obligatoire pour modifier.");
        if (!Objects.equals(current.getVersion(), entity.getVersion()))
            throw new ConflictException("La ressource a été modifiée. Relire sa version.");
        validate(entity);
        beforeUpdate(current, entity);
        copyFields(current, entity);
        validate(current);
        repository.flush();
        return prepareRead(current);
    }
    @Override
    @Transactional(readOnly = true)
    public Optional<T> findByID(Long id) {
        return repository.findById(id).map(this::prepareRead);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<T> find(T entity) {
        return findByID(entity.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<T> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::prepareRead);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<T> findAll(Specification<T> spec, Pageable pageable) {
        return (spec == null ? repository.findAll(pageable) : repository.findAll(spec, pageable)).map(this::prepareRead);
    }

    @Override
    public void deleteByID(Long id) {
        T current = locked(id); beforeDelete(current); repository.delete(current); repository.flush();
    }

    @Override
    public void delete(T entity) {
        deleteByID(entity.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Long count() {
        return repository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return repository.existsById(id);
    }
}
