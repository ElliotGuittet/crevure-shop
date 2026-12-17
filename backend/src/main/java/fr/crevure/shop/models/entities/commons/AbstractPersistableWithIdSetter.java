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

    /** Optimistic locking version. */
    @Version
    @Getter @Setter
    private Long version;

    /** Creation date, set once on insert. */
//    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    @Getter
    private LocalDateTime dateCreation;

    /** Last modification date. */
//    @UpdateTimestamp
    @Column(name = "date_modification", nullable = false)
    @Getter
    private LocalDateTime dateModification;

    @PrePersist
    protected void avantCreation() {
        this.dateCreation = LocalDateTime.now();
        this.dateModification = this.dateCreation;
    }

    @PreUpdate
    protected void avantModification() {
        this.dateModification = LocalDateTime.now();
    }
}
