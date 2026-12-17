package fr.crevure.shop.services;

import fr.crevure.shop.models.entities.Composant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste le service sur la vraie base PostgreSQL (Flyway crée le schéma).
 * Chaque test est annulé à la fin : les pièces ajoutées ici ne restent pas.
 */
@SpringBootTest
@Transactional
class ServiceComposantTest {

    private static final long ID_VALIDE = 900_001L;
    private static final long ID_SANS_PRIX = 900_002L;
    private static final long ID_INACTIF = 900_003L;
    private static final long ID_AUTRE_TYPE = 900_004L;

    @Autowired
    private IServiceComposant service;

    @Autowired
    private JdbcClient jdbc;

    @BeforeEach
    void preparerLesPieces() {
        inserer(ID_VALIDE, "cpu", "Pièce de test valide", "99.90", true);
        inserer(ID_SANS_PRIX, "cpu", "Pièce de test sans prix", null, true);
        inserer(ID_INACTIF, "cpu", "Pièce de test inactive", "50.00", false);
        inserer(ID_AUTRE_TYPE, "memory", "Pièce de test mémoire", "40.00", true);
    }

    @Test
    void listeLesComposantsPageParPage() {
        var page = service.listerProposables(null, PageRequest.of(0, 2));

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getTotalElements()).isGreaterThan(2);
    }

    @Test
    void filtreParType() {
        var page = service.listerProposables("memory", PageRequest.of(0, 1000));

        assertThat(page.getContent()).isNotEmpty().allMatch(c -> c.getCategorie().getCode().equals("memory"));
        assertThat(page.getContent()).extracting(Composant::getId).contains(ID_AUTRE_TYPE);
    }

    @Test
    void unTypeInconnuDonneUnePageVide() {
        assertThat(service.listerProposables("inconnu", PageRequest.of(0, 10)).getContent()).isEmpty();
    }

    @Test
    void ecarteLesComposantsSansPrixOuInactifs() {
        var ids = service.listerProposables("cpu", PageRequest.of(0, 1000)).getContent().stream()
                .map(Composant::getId).toList();

        assertThat(ids).contains(ID_VALIDE).doesNotContain(ID_SANS_PRIX, ID_INACTIF);
    }

    @Test
    void renvoieLeDetailDUnComposantValide() {
        var composant = service.trouverProposable(ID_VALIDE).orElseThrow();

        assertThat(composant.getNom()).isEqualTo("Pièce de test valide");
        assertThat(composant.getCategorie().getCode()).isEqualTo("cpu");
    }

    @Test
    void refuseLeDetailDUnComposantIntrouvableSansPrixOuInactif() {
        for (long id : new long[] {1_000_000L, ID_SANS_PRIX, ID_INACTIF}) {
            assertThat(service.trouverProposable(id)).isEmpty();
        }
    }

    private void inserer(long id, String categorie, String nom, String prix, boolean actif) {
        jdbc.sql("""
                        INSERT INTO composant (id, categorie_id, nom, prix, actif)
                        SELECT :id, c.id, :nom, CAST(:prix AS NUMERIC), :actif FROM categorie c WHERE c.code = :categorie
                        """)
                .param("id", id).param("categorie", categorie).param("nom", nom)
                .param("prix", prix).param("actif", actif)
                .update();
    }
}
