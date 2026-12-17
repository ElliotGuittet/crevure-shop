package fr.crevure.shop.conseil;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

import static fr.crevure.shop.conseil.Categories.CPU;
import static fr.crevure.shop.conseil.Categories.GPU;
import static org.assertj.core.api.Assertions.assertThat;

class MarquesTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "je veux un processeur Intel, plus 200 € | Intel |",
            "finalement un processeur intel et pas amd | Intel |",
            "je ne veux pas d'AMD | Intel |",
            "une carte graphique amd et pas nvdia | | AMD",
            "pas de nvidia | | AMD",
            "passe sur une Radeon | | AMD",
            "processeur intel et carte graphique amd | Intel | AMD"
    })
    void litLesMarques(String message, String processeur, String carte) {
        Map<String, String> voulues = Marques.demandees(message);

        assertThat(voulues.get(CPU)).isEqualTo(processeur);
        assertThat(voulues.get(GPU)).isEqualTo(carte);
    }

    @ParameterizedTest
    @ValueSource(strings = {"moins cher", "une meilleure carte graphique"})
    void neVoitPasDeMarqueSansEnCiter(String message) {
        assertThat(Marques.demandees(message)).isEmpty();
    }
}
