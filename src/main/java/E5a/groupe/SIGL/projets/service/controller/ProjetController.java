package E5a.groupe.SIGL.projets.service.controller;

import E5a.groupe.SIGL.projets.service.model.EtatProjet;
import E5a.groupe.SIGL.projets.service.model.Projet;
import E5a.groupe.SIGL.projets.service.model.VisibiliteProjet;
import E5a.groupe.SIGL.projets.service.service.ProjetService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/projets")
public class ProjetController {

    private final ProjetService projetService;

    public ProjetController(ProjetService projetService) {
        this.projetService = projetService;
    }

    @PostMapping
    public ResponseEntity<ProjetResponse> creer(
            @AuthenticationPrincipal Jwt jeton, @Valid @RequestBody CreationProjetRequest demande) {
        Projet projet = projetService.creer(idUtilisateur(jeton), demande.nom(), demande.description(),
                demande.client(), demande.dateDebut(), demande.dateFin(), demande.visibilite());
        return ResponseEntity.created(URI.create("/api/projets/" + projet.getIdProjet()))
                .body(ProjetResponse.depuis(projet));
    }

    @PatchMapping("/{idProjet}/visibilite")
    public ProjetResponse modifierVisibilite(@AuthenticationPrincipal Jwt jeton, @PathVariable UUID idProjet,
            @Valid @RequestBody VisibiliteProjetRequest demande) {
        return ProjetResponse.depuis(
                projetService.modifierVisibilite(idProjet, idUtilisateur(jeton), demande.visibilite()));
    }

    @GetMapping("/{idProjet}")
    public ProjetResponse consulter(@AuthenticationPrincipal Jwt jeton, @PathVariable UUID idProjet) {
        return ProjetResponse.depuis(projetService.consulter(idProjet, idUtilisateur(jeton)));
    }

    @GetMapping
    public PagedModel<ProjetResponse> rechercher(@AuthenticationPrincipal Jwt jeton,
            @RequestParam(defaultValue = "") @Size(max = 150) String recherche,
            @RequestParam(defaultValue = "0") @Min(0) @Max(1_000_000) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int taille) {
        return new PagedModel<>(projetService.rechercher(idUtilisateur(jeton), recherche, page, taille)
                .map(ProjetResponse::depuis));
    }

    static UUID idUtilisateur(Jwt jeton) {
        String sujet = jeton.getSubject();
        if (sujet != null) {
            try {
                return UUID.fromString(sujet);
            } catch (IllegalArgumentException exception) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiant Keycloak invalide", exception);
            }
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiant Keycloak manquant");
    }

    public record CreationProjetRequest(
            @NotBlank @Size(max = 150) String nom,
            String description,
            @NotBlank @Size(max = 150) String client,
            @NotNull LocalDate dateDebut,
            @NotNull LocalDate dateFin,
            VisibiliteProjet visibilite) {
    }

    public record VisibiliteProjetRequest(@NotNull VisibiliteProjet visibilite) {
    }

    public record ProjetResponse(
            UUID idProjet, String nom, String description, String client, LocalDate dateDebut, LocalDate dateFin,
            EtatProjet etat, VisibiliteProjet visibilite, UUID idChefProjet) {

        private static ProjetResponse depuis(Projet projet) {
            return new ProjetResponse(projet.getIdProjet(), projet.getNom(), projet.getDescription(),
                    projet.getClient(), projet.getDateDebut(), projet.getDateFin(), projet.getEtat(),
                    projet.getVisibilite(), projet.getIdChefProjet());
        }
    }
}
