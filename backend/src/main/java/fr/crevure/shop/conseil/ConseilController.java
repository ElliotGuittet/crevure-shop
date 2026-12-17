package fr.crevure.shop.conseil;

import fr.crevure.shop.conseil.dto.ConseilDto;
import fr.crevure.shop.conseil.dto.DemandeAffinage;
import fr.crevure.shop.conseil.dto.DemandeConseil;
import fr.crevure.shop.conseil.dto.DemandeMot;
import fr.crevure.shop.conseil.dto.MotDto;
import fr.crevure.shop.services.exceptions.InvalidRequestException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/conseil")
public class ConseilController {

    private final ConseilService service;
    private final AffinageService affinage;

    public ConseilController(ConseilService service, AffinageService affinage) {
        this.service = service;
        this.affinage = affinage;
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

    @PostMapping("/mot")
    public MotDto mot(@Valid @RequestBody DemandeMot demande) {
        return new MotDto(affinage.mot(demande));
    }

    @PostMapping("/{reference}/affiner")
    public ConseilDto affiner(@PathVariable @Size(max = 36) String reference,
                              @Valid @RequestBody DemandeAffinage demande) {
        return affinage.affiner(reference, demande);
    }
}
