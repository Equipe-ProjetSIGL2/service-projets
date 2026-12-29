package E5a.groupe.SIGL.projets.service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ErreursApi {

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail demandeInvalide(IllegalArgumentException erreur) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, erreur.getMessage());
    }
}
