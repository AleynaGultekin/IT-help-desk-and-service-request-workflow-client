
package com.group9.helpdesk.ticket.api;

import com.group9.helpdesk.ticket.domain.InvalidTicketInputException;
import com.group9.helpdesk.ticket.domain.InvalidTicketStateException;
import com.group9.helpdesk.ticket.domain.TransitionNotPermittedException;
import com.group9.helpdesk.ticket.service.TicketNotFoundException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errors.put(error.getField(), error.getDefaultMessage());
        });

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Invalid request");

        problem.setProperty("errors", errors);

        return ResponseEntity.badRequest().body(problem);
    }

    /** Unknown ticket id → 404 (D1, HD-120). */
    @ExceptionHandler(TicketNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleTicketNotFound(TicketNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    /** Missing role or relation to the ticket → 403 (D1, SR-8, HD-120). */
    @ExceptionHandler(TransitionNotPermittedException.class)
    public ResponseEntity<ProblemDetail> handleNotPermitted(TransitionNotPermittedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem);
    }

    /** Transition not allowed from the current status → 409 (D1, HD-121). */
    @ExceptionHandler(InvalidTicketStateException.class)
    public ResponseEntity<ProblemDetail> handleInvalidState(InvalidTicketStateException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }

    /** Input the domain rejects (e.g. short resolution note) → 400 (D1, HD-121). */
    @ExceptionHandler(InvalidTicketInputException.class)
    public ResponseEntity<ProblemDetail> handleInvalidInput(InvalidTicketInputException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        return ResponseEntity.badRequest().body(problem);
    }

    /** Outdated version: someone else changed the ticket first → 409 (SR-20, D1, HD-121). */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> handleOutdatedVersion(OptimisticLockingFailureException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }
}
