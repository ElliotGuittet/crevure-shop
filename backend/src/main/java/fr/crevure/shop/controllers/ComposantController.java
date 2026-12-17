package fr.crevure.shop.controllers;

import fr.crevure.shop.dtos.ComposantDto;
import fr.crevure.shop.dtos.assemblers.ComposantAssembler;
import fr.crevure.shop.fiche.AvisComposant;
import fr.crevure.shop.fiche.AvisIa;
import fr.crevure.shop.fiche.Caracteristique;
import fr.crevure.shop.fiche.FicheComposant;
import fr.crevure.shop.services.IServiceComposant;
import fr.crevure.shop.services.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/composants")
@RequiredArgsConstructor
public class ComposantController {

    private final IServiceComposant service;
    private final ComposantAssembler assembler;
    private final FicheComposant fiche;
    private final AvisComposant avis;

    @GetMapping
    public Page<ComposantDto> lister(@RequestParam(required = false) String type,
                                     @PageableDefault(size = 50, sort = "id") Pageable pageable) {
        return service.listerProposables(type, pageable).map(assembler::toDto);
    }

    @GetMapping("/{id}")
    public ComposantDto detail(@PathVariable Long id) {
        return service.trouverProposable(id)
                .map(assembler::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Composant introuvable : " + id));
    }

    @GetMapping("/{id}/caracteristiques")
    public List<Caracteristique> caracteristiques(@PathVariable Long id) {
        return fiche.caracteristiques(id)
                .orElseThrow(() -> new ResourceNotFoundException("Composant introuvable : " + id));
    }

    @GetMapping("/{id}/avis")
    public AvisIa avis(@PathVariable Long id) {
        return avis.avis(id)
                .orElseThrow(() -> new ResourceNotFoundException("Composant introuvable : " + id));
    }
}
