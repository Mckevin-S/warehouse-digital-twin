package com.mckevin.warehousetwin.adapter.in.web;

import com.mckevin.warehousetwin.application.DuplicateScenarioNameException;
import com.mckevin.warehousetwin.domain.model.InvalidScenarioException;
import com.mckevin.warehousetwin.domain.model.NotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

/** Traduit les erreurs en réponses RFC 7807, avec la liste des problèmes en français. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class ApiExceptionHandler {

    @ExceptionHandler(InvalidScenarioException.class)
    ProblemDetail invalid(InvalidScenarioException e) {
        return problem(HttpStatus.BAD_REQUEST, "Scénario invalide", e.errors());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalidBody(MethodArgumentNotValidException e) {
        List<String> errors = e.getBindingResult().getFieldErrors().stream()
                .map(f -> "Le champ « " + f.getField().replace("parameters.", "") + " » est obligatoire.")
                .sorted()
                .toList();
        return problem(HttpStatus.BAD_REQUEST, "Scénario invalide", errors);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ProblemDetail unreadable(Exception e) {
        return problem(HttpStatus.BAD_REQUEST, "Requête illisible",
                List.of("Le corps ou les paramètres de la requête ne sont pas au format attendu."));
    }

    @ExceptionHandler(NotFoundException.class)
    ProblemDetail notFound(NotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "Introuvable", List.of(e.getMessage()));
    }

    @ExceptionHandler(DuplicateScenarioNameException.class)
    ProblemDetail duplicate(DuplicateScenarioNameException e) {
        return problem(HttpStatus.CONFLICT, "Nom déjà utilisé", List.of(e.getMessage()));
    }

    private static ProblemDetail problem(HttpStatus status, String title, List<String> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, String.join(" ", errors));
        problem.setTitle(title);
        problem.setProperty("errors", errors);
        return problem;
    }
}
