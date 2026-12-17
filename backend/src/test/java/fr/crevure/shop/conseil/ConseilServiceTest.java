package fr.crevure.shop.conseil;

import fr.crevure.shop.conseil.dto.ConseilDto;
import fr.crevure.shop.conseil.dto.PieceConseilDto;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Le moteur sur les 800 vraies pièces de la base, sans appeler le modèle. */
@SpringBootTest
class ConseilServiceTest {

    @Autowired
    private ConseilService service;

    @MockitoBean
    private RedacteurExplication redacteur;

    @ParameterizedTest
    @ValueSource(ints = {500, 700, 900, 1200, 1500, 2000, 3000, 5000})
    void chaqueBudgetDonneUnPcCompletCompatibleEtDansLeBudget(int budget) {
        when(redacteur.expliquer(any(), any(), any(), any())).thenReturn("explication");

        ConseilDto conseil = service.conseiller(BigDecimal.valueOf(budget), List.of());

        assertThat(conseil.prixTotal()).isLessThanOrEqualTo(BigDecimal.valueOf(budget));
        List<String> types = conseil.pieces().stream().map(PieceConseilDto::type).toList();
        assertThat(types).doesNotHaveDuplicates()
                .containsAll(List.of(Categories.CPU, Categories.CARTE_MERE, Categories.MEMOIRE, Categories.STOCKAGE,
                        Categories.BOITIER, Categories.ALIMENTATION, Categories.VENTIRAD));
        if (budget >= 1200) {
            assertThat(types).contains(Categories.GPU);
        }
    }
}
