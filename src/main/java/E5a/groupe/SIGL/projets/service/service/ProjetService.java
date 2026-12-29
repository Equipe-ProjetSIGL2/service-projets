package E5a.groupe.SIGL.projets.service.service;

import E5a.groupe.SIGL.projets.service.model.Projet;
import E5a.groupe.SIGL.projets.service.model.VisibiliteProjet;
import E5a.groupe.SIGL.projets.service.repository.ProjetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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


}
