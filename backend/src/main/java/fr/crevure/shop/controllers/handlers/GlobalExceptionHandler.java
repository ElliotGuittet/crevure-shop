package fr.crevure.shop.controllers.handlers;

import fr.crevure.shop.services.exception.ConflictException;
import fr.crevure.shop.services.exception.InvalidRequestException;
import fr.crevure.shop.services.exception.ResourceNotFoundException;
import fr.crevure.shop.services.exception.ServiceException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> notFound(ResourceNotFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ProblemDetail> conflict(ConflictException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({InvalidRequestException.class, ServiceException.class})
    public ResponseEntity<ProblemDetail> invalid(ServiceException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> validation(ConstraintViolationException e) {
        String detail = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + " : " + v.getMessage())
                .collect(Collectors.joining(" ; "));
        return reponse(HttpStatus.BAD_REQUEST, detail);
    }

    @ExceptionHandler({DataIntegrityViolationException.class, PessimisticLockingFailureException.class})
    public ResponseEntity<ProblemDetail> dataConflict(RuntimeException e) {
        return reponse(HttpStatus.CONFLICT, "Conflit de données ou de concurrence. Relire la ressource.");
    }

    private ResponseEntity<ProblemDetail> reponse(HttpStatus statut, String detail) {
        return ResponseEntity.status(statut).body(ProblemDetail.forStatusAndDetail(statut, detail));
    }
}