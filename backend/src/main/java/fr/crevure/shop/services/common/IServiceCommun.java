package fr.crevure.shop.services.common;

import fr.crevure.shop.services.exception.ServiceException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;
import java.util.Optional;

public interface IServiceCommun<T, ID>{
    T create(T entity);

    Collection<T> saveAll(Collection<T> entities);

    T update(T entity) throws ServiceException;

    Optional<T> findByID(ID id);

    Optional<T> find(T entity);

    Page<T> findAll(Pageable pageable);

    Page<T> findAll(Specification<T> spec, Pageable pageable);

    void deleteByID(ID id);

    void delete(T entity) throws ServiceException;

    Long count();

    boolean existsById(ID id);
}
