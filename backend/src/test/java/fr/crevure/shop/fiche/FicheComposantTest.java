package fr.crevure.shop.fiche;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class FicheComposantTest {

    @Autowired
    private FicheComposant fiche;

    @Autowired
    private JdbcClient jdbc;

    @Test
    void chaquePieceActiveADesCaracteristiques() {
        List<Long> ids = jdbc.sql("SELECT id FROM composant WHERE actif").query(Long.class).list();
        for (long id : ids) {
            assertThat(fiche.caracteristiques(id)).get().asList().isNotEmpty();
        }
    }

    @Test
    void uneMemoireAfficheSesBarrettesEtSaFrequence() {
        long id = jdbc.sql("SELECT c.id FROM composant c JOIN categorie k ON k.id = c.categorie_id "
                + "WHERE k.code = 'memory' AND c.actif LIMIT 1").query(Long.class).single();

        List<String> libelles = fiche.caracteristiques(id).orElseThrow().stream().map(Caracteristique::libelle).toList();

        assertThat(libelles).contains("Capacité", "Barrettes", "Fréquence");
    }

    @Test
    void unePieceInconnueNaPasDeFiche() {
        assertThat(fiche.caracteristiques(-1)).isEmpty();
    }
}
