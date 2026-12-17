package fr.crevure.shop.repositories.commons;

import fr.crevure.shop.models.entities.commons.AbstractPersistableWithIdSetter;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/** Common repository contract. */
@NoRepositoryBean
public interface BaseRepository<T extends AbstractPersistableWithIdSetter<Long>> extends JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from #{#entityName} e where e.id = :id")
    Optional<T> findForUpdate(@Param("id") Long id);
}
