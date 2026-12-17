package fr.crevure.shop.conseil;

import fr.crevure.shop.conseil.dto.ConseilDto;
import fr.crevure.shop.conseil.dto.DemandeConseil;
import fr.crevure.shop.services.exceptions.InvalidRequestException;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/conseil")
public class ConseilController {

    private final ConseilService service;

    public ConseilController(ConseilService service) {
        this.service = service;
    }

    @PostMapping("/budget")
    public ConseilDto budget(@Valid @RequestBody DemandeConseil demande) {
        return service.conseiller(demande.budget(), List.of());
    }

    @PostMapping("/completer")
    public ConseilDto completer(@Valid @RequestBody DemandeConseil demande) {
        if (demande.piecesOuVide().isEmpty()) {
            throw new InvalidRequestException("Choisis au moins une pièce à compléter.");
        }
        return service.conseiller(demande.budget(), demande.piecesOuVide());
    }
}
