package fr.crevure.shop.conseil;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class RefroidissementTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "je veux un watercooling pour le refroidissement | AIO",
            "mets un water cooling | AIO",
            "un refroidissement liquide | AIO",
            "pas de watercooling | Air",
            "plutôt un ventirad | Air"
    })
    void litLeType(String message, String type) {
        assertThat(Refroidissement.demande(message)).hasValue(type);
    }

    @ParameterizedTest
    @ValueSource(strings = {"un meilleur refroidissement", "une meilleure carte graphique"})
    void neVoitRienSansTypeCite(String message) {
        assertThat(Refroidissement.demande(message)).isEmpty();
    }
}
