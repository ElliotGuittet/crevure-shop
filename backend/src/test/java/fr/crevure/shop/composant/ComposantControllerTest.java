package fr.crevure.shop.composant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ComposantController.class)
class ComposantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ComposantService service;

    @Test
    void renvoieLesComposantsPageParPage() throws Exception {
        var processeur = new Categorie((short) 1, "cpu", "Processeur", true, (short) 1);
        var cpu = new Composant(1L, processeur, "Ryzen 5 7600", "AMD", new BigDecimal("199.99"), true);
        when(service.lister(isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(ComposantDto.depuis(cpu)), PageRequest.of(0, 50), 1));

        mockMvc.perform(get("/api/composants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nom").value("Ryzen 5 7600"))
                .andExpect(jsonPath("$.content[0].categorie").value("Processeur"))
                .andExpect(jsonPath("$.content[0].type").value("cpu"))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void transmetLeFiltreTypeAuService() throws Exception {
        var processeur = new Categorie((short) 1, "cpu", "Processeur", true, (short) 1);
        var cpu = new Composant(1L, processeur, "Ryzen 5 7600", "AMD", new BigDecimal("199.99"), true);
        when(service.lister(eq("cpu"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(ComposantDto.depuis(cpu)), PageRequest.of(0, 50), 1));

        mockMvc.perform(get("/api/composants").param("type", "cpu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].type").value("cpu"));
    }
}
