package fr.crevure.shop.controllers;

import fr.crevure.shop.dtos.assemblers.ComposantAssembler;
import fr.crevure.shop.fiche.AvisComposant;
import fr.crevure.shop.fiche.FicheComposant;
import fr.crevure.shop.models.entities.Categorie;
import fr.crevure.shop.models.entities.Composant;
import fr.crevure.shop.services.IServiceComposant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ComposantController.class)
@Import(ComposantAssembler.class)
class ComposantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IServiceComposant service;

    @MockitoBean
    private FicheComposant fiche;

    @MockitoBean
    private AvisComposant avis;

    @Test
    void renvoieLesComposantsPageParPage() throws Exception {
        when(service.listerProposables(isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(processeur()), PageRequest.of(0, 50), 1));

        mockMvc.perform(get("/api/composants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nom").value("Ryzen 5 7600"))
                .andExpect(jsonPath("$.content[0].categorie").value("Processeur"))
                .andExpect(jsonPath("$.content[0].type").value("cpu"))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void transmetLeFiltreTypeAuService() throws Exception {
        when(service.listerProposables(eq("cpu"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(processeur()), PageRequest.of(0, 50), 1));

        mockMvc.perform(get("/api/composants").param("type", "cpu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].type").value("cpu"));
    }

    @Test
    void renvoieLeDetailDUnComposant() throws Exception {
        when(service.trouverProposable(1L)).thenReturn(Optional.of(processeur()));

        mockMvc.perform(get("/api/composants/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Ryzen 5 7600"))
                .andExpect(jsonPath("$.type").value("cpu"));
    }

    @Test
    void detailInconnuRenvoie404() throws Exception {
        when(service.trouverProposable(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/composants/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Composant introuvable : 99"));
    }

    @Test
    void identifiantInvalideRenvoie400() throws Exception {
        mockMvc.perform(get("/api/composants/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
    }

    private static Composant processeur() {
        var categorie = new Categorie("cpu", "Processeur", true, 1);
        var cpu = new Composant(categorie, "Ryzen 5 7600", "AMD", new BigDecimal("199.99"), true, null);
        cpu.setId(1L);
        return cpu;
    }
}
