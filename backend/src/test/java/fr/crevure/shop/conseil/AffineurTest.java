package fr.crevure.shop.conseil;

import fr.crevure.shop.services.exceptions.InvalidRequestException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static fr.crevure.shop.conseil.Categories.GPU;
import static fr.crevure.shop.conseil.Consigne.Cible.CARTE_GRAPHIQUE;
import static fr.crevure.shop.conseil.Consigne.Sens.MOINS_CHER;
import static fr.crevure.shop.conseil.Consigne.Sens.PLUS_PUISSANT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AffineurTest {

    private final Affineur affineur = new Affineur(new MoteurConfiguration());

    private final Piece petit = gpu(1, "200");
    private final Piece moyen = gpu(2, "300");
    private final Piece grand = gpu(3, "400");
    private final List<Piece> catalogue = List.of(petit, moyen, grand);
    private final Map<String, Piece> config = new LinkedHashMap<>(Map.of(GPU, moyen));

    @Test
    void moinsCherPrendUnePieceMoinsChere() {
        assertThat(affiner(MOINS_CHER, 300_00, Set.of()).get(GPU)).isEqualTo(petit);
    }

    @Test
    void plusPuissantResteDansLeBudget() {
        assertThat(affiner(PLUS_PUISSANT, 400_00, Set.of()).get(GPU)).isEqualTo(grand);
    }

    @Test
    void plusPuissantSansArgentDitCeQuiManque() {
        assertThatThrownBy(() -> affiner(PLUS_PUISSANT, 350_00, Set.of()))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("Il manque 50,00 €");
    }

    @Test
    void neRemplacePasUnePieceChoisieParLeClient() {
        assertThatThrownBy(() -> affiner(MOINS_CHER, 300_00, Set.of(moyen.id())))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void changeLaPuceDeLaCarteGraphique() {
        Piece radeon = carte(4, "Radeon", "350");

        assertThat(affineur.changerMarques(config, Set.of(), 400_00, Map.of(GPU, "AMD"), List.of(moyen, radeon))
                .get(GPU)).isEqualTo(radeon);
        assertThatThrownBy(() -> affineur.changerMarques(config, Set.of(), 300_00, Map.of(GPU, "AMD"),
                List.of(moyen, radeon))).hasMessageContaining("Il manque 50,00 €");
    }

    private Map<String, Piece> affiner(Consigne.Sens sens, long budget, Set<Long> imposes) {
        return affineur.affiner(config, imposes, budget, new Consigne(CARTE_GRAPHIQUE, sens), catalogue, false);
    }

    private static Piece gpu(long id, String prix) {
        return carte(id, "GPU", prix);
    }

    private static Piece carte(long id, String puce, String prix) {
        return new Piece(id, GPU, "Carte graphique", "Marque", puce + " " + id, new BigDecimal(prix), null, null,
                Set.of(), null, null, Set.of(), 250, null, 100, null, null, null, false, null, null, "",
                Double.parseDouble(prix));
    }
}
