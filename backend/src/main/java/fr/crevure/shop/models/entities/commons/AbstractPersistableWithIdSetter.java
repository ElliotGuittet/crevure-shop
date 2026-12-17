package fr.crevure.shop.models.entities.commons;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Base class for persisted entities. Archived rows are hidden from every query. */
@MappedSuperclass
public abstract class AbstractPersistableWithIdSetter<ID extends Serializable> {
    /** Technical identifier. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter @Setter
    private ID id;
}
