package E5a.groupe.SIGL.projets.service.controller;

import E5a.groupe.SIGL.projets.service.service.EquipeService;
import E5a.groupe.SIGL.projets.service.service.EquipeService.EquipeVue;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projets/{idProjet}/equipes")
public class EquipeController {

    private final EquipeService equipeService;

    public EquipeController(EquipeService equipeService) {
        this.equipeService = equipeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipeVue creer(@AuthenticationPrincipal Jwt jeton, @PathVariable UUID idProjet,
            @Valid @RequestBody CreationEquipeRequest demande) {
        return equipeService.creer(idProjet, ProjetController.idUtilisateur(jeton), demande.nom());
    }

    @GetMapping
    public List<EquipeVue> lister(@AuthenticationPrincipal Jwt jeton, @PathVariable UUID idProjet) {
        return equipeService.lister(idProjet, ProjetController.idUtilisateur(jeton));
    }

    @PutMapping("/{idEquipe}/membres/{idMembre}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ajouterMembre(@AuthenticationPrincipal Jwt jeton, @PathVariable UUID idProjet,
            @PathVariable UUID idEquipe, @PathVariable UUID idMembre) {
        equipeService.ajouterMembre(idProjet, idEquipe, ProjetController.idUtilisateur(jeton), idMembre);
    }

    @DeleteMapping("/{idEquipe}/membres/{idMembre}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirerMembre(@AuthenticationPrincipal Jwt jeton, @PathVariable UUID idProjet,
            @PathVariable UUID idEquipe, @PathVariable UUID idMembre) {
        equipeService.retirerMembre(idProjet, idEquipe, ProjetController.idUtilisateur(jeton), idMembre);
    }

    public record CreationEquipeRequest(@NotBlank @Size(max = 150) String nom) {
    }
}
