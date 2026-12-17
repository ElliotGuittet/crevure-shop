package fr.crevure.shop.composant;

import fr.crevure.shop.controllers.ComposantController;
import fr.crevure.shop.dtos.assemblers.ComposantAssembler;
import fr.crevure.shop.models.entities.Categorie;
import fr.crevure.shop.models.entities.Composant;
import fr.crevure.shop.repository.ComposantRepository;
import fr.crevure.shop.services.IServiceComposant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ComposantController.class)
@Import(ComposantAssembler.class)
class ComposantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IServiceComposant service;

    @Test
    void renvoieLesComposantsPageParPage() throws Exception {
        var processeur = new Categorie((short) 1, "cpu", "Processeur", true, (short) 1);
        var cpu = new Composant(processeur, "Ryzen 5 7600", "AMD", new BigDecimal("199.90"), true);
        cpu.setId(1L);

        when(service.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(cpu), PageRequest.of(0, 50), 1));

        mockMvc.perform(get("/api/composants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nom").value("Ryzen 5 7600"))
                .andExpect(jsonPath("$.content[0].categorie").value("Processeur"))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void detailInconnuRenvoie404() throws Exception {
        when(service.findByID(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/composants/99"))
                .andExpect(status().isNotFound());
    }
}