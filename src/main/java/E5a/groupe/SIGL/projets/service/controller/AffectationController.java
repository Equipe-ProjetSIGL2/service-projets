package E5a.groupe.SIGL.projets.service.controller;

import E5a.groupe.SIGL.projets.service.service.AffectationService;
import E5a.groupe.SIGL.projets.service.service.AffectationService.AffectationVue;
import E5a.groupe.SIGL.projets.service.service.AffectationService.AuteurAffectation;
import E5a.groupe.SIGL.projets.service.service.AffectationService.DecisionVue;
import E5a.groupe.SIGL.projets.service.service.ApprentisClient.PeriodeCalendrier;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projets/{idProjet}/affectations")
public class AffectationController {

    private final AffectationService affectationService;

    public AffectationController(AffectationService affectationService) {
        this.affectationService = affectationService;
    }

    @GetMapping("/apercu")
    public List<PeriodeCalendrier> previsualiser(JwtAuthenticationToken authentification, @PathVariable UUID idProjet,
            @RequestParam UUID idApprenti,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return affectationService.previsualiser(idProjet, auteur(authentification), idApprenti, debut, fin);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AffectationVue creer(JwtAuthenticationToken authentification, @PathVariable UUID idProjet,
            @Valid @RequestBody CreationAffectationRequest demande) {
        return affectationService.creer(idProjet, auteur(authentification), demande.idApprenti(), demande.role(),
                demande.taux(), demande.dateDebut(), demande.dateFin());
    }

    @PatchMapping("/{idAffectation}/decision")
    public DecisionVue decider(@AuthenticationPrincipal Jwt jeton, @PathVariable UUID idProjet,
            @PathVariable UUID idAffectation, @Valid @RequestBody DecisionAffectationRequest demande) {
        return affectationService.decider(idProjet, idAffectation, ProjetController.idUtilisateur(jeton),
                demande.decision() == DecisionAffectation.VALIDER, jeton.getTokenValue());
    }

    private static AuteurAffectation auteur(JwtAuthenticationToken authentification) {
        boolean administrateur = authentification.getAuthorities().stream()
                .anyMatch(role -> "ROLE_ADMIN".equals(role.getAuthority()));
        return new AuteurAffectation(ProjetController.idUtilisateur(authentification.getToken()), administrateur,
                authentification.getToken().getTokenValue());
    }

    public record CreationAffectationRequest(
            @NotNull UUID idApprenti, @NotBlank @Size(max = 150) String role, @NotNull @Min(1) @Max(100) Integer taux,
            @NotNull LocalDate dateDebut, @NotNull LocalDate dateFin) {
    }

    public record DecisionAffectationRequest(@NotNull DecisionAffectation decision) {
    }

    public enum DecisionAffectation {
        VALIDER,
        REFUSER
    }
}
