package fr.crevure.shop.services;

import fr.crevure.shop.models.entities.Composant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sans transaction de test, comme dans le contrôleur : la catégorie doit être déjà chargée
 * quand le service rend la main. Lit les données de la base, n'écrit rien.
 */
@SpringBootTest
class ServiceComposantHorsTransactionTest {

    @Autowired
    private IServiceComposant service;

    @Test
    void laCategorieEstLisibleApresLAppelAuService() {
        Composant liste = service.listerProposables("cpu", PageRequest.of(0, 1)).getContent().getFirst();
        Composant detail = service.trouverProposable(liste.getId()).orElseThrow();

        assertThat(liste.getCategorie().getLibelle()).isEqualTo("Processeur");
        assertThat(detail.getCategorie().getLibelle()).isEqualTo("Processeur");
        assertThat(detail).isEqualTo(liste);
    }
}
