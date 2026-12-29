package E5a.groupe.SIGL.projets.service.service;

import E5a.groupe.SIGL.projets.service.model.Projet;
import E5a.groupe.SIGL.projets.service.model.VisibiliteProjet;
import E5a.groupe.SIGL.projets.service.repository.ProjetRepository;
import E5a.groupe.SIGL.projets.service.repository.ProjetSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class ProjetService {

    private final ProjetRepository projetRepository;

    public ProjetService(ProjetRepository projetRepository) {
        this.projetRepository = projetRepository;
    }

    @Transactional
    public Projet creer(
            UUID idChefProjet, String nom, String description, String client, LocalDate dateDebut, LocalDate dateFin,
            VisibiliteProjet visibilite) {
        Projet projet = new Projet(nom, description, client, dateDebut, dateFin, visibilite, idChefProjet);
        return projetRepository.save(projet);
    }

    @Transactional
    public Projet modifierVisibilite(UUID idProjet, UUID idChefProjet, VisibiliteProjet visibilite) {
        Projet projet = chargerProjetDuChef(idProjet, idChefProjet);
        projet.modifierVisibilite(visibilite);
        return projet;
    }

    @Transactional(readOnly = true)
    public Projet consulter(UUID idProjet, UUID idUtilisateur) {
        return projetRepository.findOne(ProjetSpecifications.visiblePar(idUtilisateur)
                        .and((projet, requete, cb) -> cb.equal(projet.get("idProjet"), idProjet)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet introuvable"));
    }

    @Transactional(readOnly = true)
    public Page<Projet> rechercher(UUID idUtilisateur, String recherche, int page, int taille) {
        return projetRepository.findAll(
                ProjetSpecifications.visiblePar(idUtilisateur).and(ProjetSpecifications.nomContient(recherche)),
                PageRequest.of(page, taille, Sort.by("nom", "idProjet")));
    }

    Projet chargerProjetDuChef(UUID idProjet, UUID idChefProjet) {
        return projetRepository.findByIdProjetAndIdChefProjet(idProjet, idChefProjet)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet introuvable"));
    }

    Projet chargerProjet(UUID idProjet) {
        return projetRepository.findById(idProjet)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Projet introuvable"));
    }
}
