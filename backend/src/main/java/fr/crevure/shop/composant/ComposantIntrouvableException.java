package fr.crevure.shop.composant;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ComposantIntrouvableException extends RuntimeException {

    public ComposantIntrouvableException(Long id) {
        super("Composant introuvable : " + id);
    }
}
