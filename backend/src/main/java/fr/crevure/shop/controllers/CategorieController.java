package fr.crevure.shop.controllers;

import fr.crevure.shop.dtos.CategorieDto;
import fr.crevure.shop.dtos.PageDto;
import fr.crevure.shop.dtos.assemblers.CategorieDtoAssembler;
import fr.crevure.shop.models.entities.Categorie;
import fr.crevure.shop.services.CategorieService;
import fr.crevure.shop.services.exceptions.ResourceNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategorieController {

    private final CategorieService service;
    private final CategorieDtoAssembler assembler;

    @GetMapping({"/"})
    public ResponseEntity<PageDto<CategorieDto>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageDto.from(service.findAll(pageable).map(assembler::toDto)));
    }

    @GetMapping("/{id}/")
    public ResponseEntity<CategorieDto> getCategorie(@PathVariable Short id){
        return ResponseEntity.ok(assembler.toDto(service.findByID(id).orElseThrow(() -> new ResourceNotFoundException("Ressource introuvable : " + id))));
    }

    @PostMapping({"/"})
    public ResponseEntity<CategorieDto> create(@Valid @RequestBody CategorieDto dto) {
        Categorie entity = service.create(assembler.toEntity(dto));
        return  ResponseEntity.status(HttpStatus.CREATED).body(assembler.toDto(entity));
    }

    @PutMapping({ "/{id}/"})
    public ResponseEntity<CategorieDto> update(@PathVariable Short id, @Valid @RequestBody CategorieDto dto) {
        Categorie entity = assembler.toEntity(dto);
        entity.setId(id);
        return ResponseEntity.ok(assembler.toDto(service.update(entity)));
    }

    @DeleteMapping({ "/{id}/"})
    public ResponseEntity<Void> delete(@PathVariable Short id) {
        service.deleteByID(id); return ResponseEntity.noContent().build();
    }

}
