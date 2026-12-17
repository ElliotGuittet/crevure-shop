package fr.crevure.shop.conseil;

import fr.crevure.shop.services.exceptions.InvalidRequestException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static fr.crevure.shop.conseil.Categories.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoteurConfigurationTest {

    private final MoteurConfiguration moteur = new MoteurConfiguration();
    private long prochainId = 1;

    private final Piece cpuAm4 = cpu("Ryzen AM4", "150", "AM4", 65, false);
    private final Piece cpuAm4Igpu = cpu("Ryzen AM4 G", "120", "AM4", 65, true);
    private final Piece cpuLga = cpu("Core LGA", "300", "LGA1700", 125, false);
    private final Piece carteAm4 = carteMere("Carte AM4", "90", "AM4", "DDR4");
    private final Piece carteLga = carteMere("Carte LGA", "150", "LGA1700", "DDR5");
    private final Piece ddr4x8 = memoire("DDR4 8 Go", "40", "DDR4", 8);
    private final Piece ddr4x16 = memoire("DDR4 16 Go", "70", "DDR4", 16);
    private final Piece ddr5x16 = memoire("DDR5 16 Go", "120", "DDR5", 16);
    private final Piece ssd256 = stockage("SSD 256", "30", "SSD", 256);
    private final Piece ssd500 = stockage("SSD 500", "50", "SSD", 500);
    private final Piece hdd4000 = stockage("HDD 4 To", "60", "HDD", 4000);
    private final Piece gpuPetit = gpu("GPU 6 Go", "300", 130, 200);
    private final Piece gpuLong = gpu("GPU long", "700", 250, 340);
    private final Piece boitier = boitier("Boîtier", "50", 330, 160);
    private final Piece ventiradBas = ventirad("Ventirad bas", "15", "Air", 60);
    private final Piece ventiradTour = ventirad("Ventirad tour", "35", "Air", 155);
    private final Piece alim450 = alimentation("Alim 450", "40", 450);
    private final Piece alim650 = alimentation("Alim 650", "70", 650);

    private final List<Piece> catalogue = List.of(cpuAm4, cpuAm4Igpu, cpuLga, carteAm4, carteLga, ddr4x8, ddr4x16,
            ddr5x16, ssd256, ssd500, hdd4000, gpuPetit, gpuLong, boitier, ventiradBas, ventiradTour, alim450, alim650);

    @Test
    void uneConfigurationRespecteLeBudgetEtLaCompatibilite() {
        for (long budget : List.of(400_00L, 600_00L, 900_00L, 1200_00L, 2000_00L)) {
            Map<String, Piece> config = moteur.composer(budget, List.of(), catalogue);

            assertThat(MoteurConfiguration.total(config)).isLessThanOrEqualTo(budget);
            List<Piece> deja = new ArrayList<>();
            for (Piece piece : config.values()) {
                assertThat(Compatibilite.probleme(piece, deja)).isEmpty();
                deja.add(piece);
            }
        }
    }

    @Test
    void sansCarteGraphiqueLeProcesseurADesGraphismesIntegres() {
        Map<String, Piece> config = moteur.composer(450_00L, List.of(), catalogue);

        assertThat(config).doesNotContainKey(GPU);
        assertThat(config.get(CPU).graphiqueIntegre()).isTrue();
    }

    @Test
    void preferePlusDeMemoireEtUnSsdQuandLeBudgetLePermet() {
        Map<String, Piece> config = moteur.composer(1000_00L, List.of(), catalogue);

        assertThat(config.get(MEMOIRE).capaciteGo()).isGreaterThanOrEqualTo(16);
        assertThat(config.get(STOCKAGE).sousType()).isEqualTo("SSD");
    }

    @Test
    void unProcesseurGourmandAUnVentiradTour() {
        Map<String, Piece> config = moteur.composer(1500_00L, List.of(cpuLga), catalogue);

        assertThat(config.get(VENTIRAD)).isEqualTo(ventiradTour);
    }

    @Test
    void gardeLesPiecesImposees() {
        Map<String, Piece> config = moteur.composer(1000_00L, List.of(cpuAm4, ddr4x8), catalogue);

        assertThat(config.get(CPU)).isEqualTo(cpuAm4);
        assertThat(config.get(MEMOIRE)).isEqualTo(ddr4x8);
        assertThat(config.get(CARTE_MERE)).isEqualTo(carteAm4);
    }

    @Test
    void refuseDesPiecesImposeesIncompatibles() {
        assertThatThrownBy(() -> moteur.composer(1000_00L, List.of(cpuAm4, carteLga), catalogue))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("incompatibles");
    }

    @Test
    void refuseDeuxPiecesDeLaMemeCategorie() {
        assertThatThrownBy(() -> moteur.composer(1000_00L, List.of(cpuAm4, cpuLga), catalogue))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("Une seule pièce par catégorie");
    }

    @Test
    void indiqueLeBudgetMinimumQuandIlManque() {
        assertThatThrownBy(() -> moteur.composer(100_00L, List.of(), catalogue))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("il faut au moins 385.00 €");
    }

    @Test
    void uneCarteGraphiqueTropLongueNeRentrePasDansLeBoitier() {
        assertThat(Compatibilite.probleme(gpuLong, boitier)).isPresent();
        assertThat(Compatibilite.probleme(gpuPetit, boitier)).isEmpty();
    }

    @Test
    void lAlimentationDoitCouvrirProcesseurEtCarteGraphique() {
        assertThat(Compatibilite.puissanceNecessaireW(List.of(cpuLga, gpuLong))).isEqualTo(563);
        assertThat(Compatibilite.probleme(alim450, List.of(cpuLga, gpuLong))).isPresent();
        assertThat(Compatibilite.probleme(alim650, List.of(cpuLga, gpuLong))).isEmpty();
    }

    private Piece cpu(String nom, String prix, String socket, int w, boolean igpu) {
        return piece(CPU, nom, prix, socket, Set.of(), null, null, Set.of(), null, null, w, null, null, null, igpu, null, null);
    }

    private Piece carteMere(String nom, String prix, String socket, String memoire) {
        return piece(CARTE_MERE, nom, prix, socket, Set.of(), memoire, "ATX", Set.of(), null, null, null, null, null, null, false, null, null);
    }

    private Piece memoire(String nom, String prix, String type, int go) {
        return piece(MEMOIRE, nom, prix, null, Set.of(), type, null, Set.of(), null, null, null, null, null, null, false, null, go);
    }

    private Piece stockage(String nom, String prix, String type, int go) {
        return piece(STOCKAGE, nom, prix, null, Set.of(), null, null, Set.of(), null, null, null, null, null, null, false, type, go);
    }

    private Piece gpu(String nom, String prix, int w, int mm) {
        return piece(GPU, nom, prix, null, Set.of(), null, null, Set.of(), mm, null, w, null, null, null, false, null, null);
    }

    private Piece boitier(String nom, String prix, int gpuMax, int ventiradMax) {
        return piece(BOITIER, nom, prix, null, Set.of(), null, null, Set.of("ATX"), null, gpuMax, null, null, null, ventiradMax, false, null, null);
    }

    private Piece ventirad(String nom, String prix, String type, int mm) {
        return piece(VENTIRAD, nom, prix, null, Set.of("AM4", "LGA1700"), null, null, Set.of(), null, null, null, null, mm, null, false, type, null);
    }

    private Piece alimentation(String nom, String prix, int w) {
        return piece(ALIMENTATION, nom, prix, null, Set.of(), null, null, Set.of(), null, null, null, w, null, null, false, null, null);
    }

    private Piece piece(String type, String nom, String prix, String socket, Set<String> sockets, String memoire,
                        String format, Set<String> formats, Integer gpuMm, Integer gpuMaxMm, Integer conso,
                        Integer puissance, Integer ventiradMm, Integer ventiradMaxMm, boolean igpu,
                        String sousType, Integer capacite) {
        BigDecimal p = new BigDecimal(prix);
        double valeur = switch (type) {
            case MEMOIRE, STOCKAGE -> capacite * ("HDD".equals(sousType) ? 0.1 : 1);
            case ALIMENTATION -> 1;
            default -> p.doubleValue();
        };
        return new Piece(prochainId++, type, type, "Test", nom, p, null, socket, sockets, memoire, format, formats,
                gpuMm, gpuMaxMm, conso, puissance, ventiradMm, ventiradMaxMm, igpu, sousType, capacite, "", valeur);
    }
}
