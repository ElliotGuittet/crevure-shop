package fr.crevure.shop.fiche;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AvisComposantTest {

    @Test
    void laGammeSuitLeRangDuPrixDansLaCategorie() {
        assertThat(AvisComposant.gamme(0.0)).isEqualTo("entrée de gamme");
        assertThat(AvisComposant.gamme(0.5)).isEqualTo("milieu de gamme");
        assertThat(AvisComposant.gamme(1.0)).isEqualTo("haut de gamme");
    }
}
