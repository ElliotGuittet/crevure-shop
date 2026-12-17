package fr.crevure.shop.controllers.handlers;

import fr.crevure.shop.services.exceptions.InvalidRequestException;
import fr.crevure.shop.services.exceptions.ResourceNotFoundException;
import fr.crevure.shop.services.exceptions.ServiceException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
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
    @ExceptionHandler(ResourceNotFoundException.class) public ResponseEntity<ProblemDetail> notFound(ResourceNotFoundException e) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage())); }
    //@ExceptionHandler({ConflictException.class, PCException.class, ProcesseureException.class}) public ResponseEntity<ProblemDetail> conflict(RuntimeException e) { return ResponseEntity.status(HttpStatus.CONFLICT).body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage())); }
    @ExceptionHandler({InvalidRequestException.class, ServiceException.class}) public ResponseEntity<ProblemDetail> invalid(ServiceException e) { return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage())); }
    @ExceptionHandler(ConstraintViolationException.class) public ResponseEntity<ProblemDetail> validation(ConstraintViolationException e) { return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getConstraintViolations().stream().map(v -> v.getPropertyPath() + ": " + v.getMessage()).collect(Collectors.joining("; ")))); }
    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class, PessimisticLockingFailureException.class}) public ResponseEntity<ProblemDetail> dataConflict(RuntimeException e) { return ResponseEntity.status(HttpStatus.CONFLICT).body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Conflit de données ou de concurrence. Relire la ressource.")); }
}
