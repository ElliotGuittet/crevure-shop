package fr.crevure.shop.conseil;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class RallongeTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "le budget a augmenter de 200 € augment la carte graphique | 140000",
            "mon budget augmente de 200 euros | 140000",
            "augmente le budget de 200€ | 140000",
            "ajoute 200 € au budget | 140000",
            "j'ai 200 € de plus | 140000",
            "mon budget passe à 1 500 € | 150000",
            "je veux un processeur Intel, plus 200 € | 140000"
    })
    void litLaHausseDeBudget(String message, long attendu) {
        assertThat(Rallonge.nouveauBudget(message, 1200_00)).hasValue(attendu);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "une meilleure carte graphique",
            "je veux 200 Go de plus",
            "mon budget passe à 900 €",
            "le budget est de 1200 €"
    })
    void neChangeRienSansHausse(String message) {
        assertThat(Rallonge.nouveauBudget(message, 1200_00)).isEmpty();
    }
}
