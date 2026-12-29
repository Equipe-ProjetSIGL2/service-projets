package E5a.groupe.SIGL.projets.service.service;

import E5a.groupe.SIGL.projets.service.model.Equipe;
import E5a.groupe.SIGL.projets.service.model.Projet;
import E5a.groupe.SIGL.projets.service.repository.EquipeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class EquipeService {

    private final EquipeRepository equipeRepository;
    private final ProjetService projetService;

    public EquipeService(EquipeRepository equipeRepository, ProjetService projetService) {
        this.equipeRepository = equipeRepository;
        this.projetService = projetService;
    }

    @Transactional
    public EquipeVue creer(UUID idProjet, UUID idChefProjet, String nom) {
        Projet projet = projetService.chargerProjetDuChef(idProjet, idChefProjet);
        return EquipeVue.depuis(equipeRepository.save(new Equipe(projet, nom)));
    }

    @Transactional(readOnly = true)
    public List<EquipeVue> lister(UUID idProjet, UUID idChefProjet) {
        projetService.chargerProjetDuChef(idProjet, idChefProjet);
        return equipeRepository.findAllByProjet_IdProjetOrderByNomAscIdEquipeAsc(idProjet).stream()
                .map(EquipeVue::depuis)
                .toList();
    }

    @Transactional
    public void ajouterMembre(UUID idProjet, UUID idEquipe, UUID idChefProjet, UUID idMembre) {
        chargerEquipeDuChef(idProjet, idEquipe, idChefProjet).ajouterMembre(idMembre);
    }

    @Transactional
    public void retirerMembre(UUID idProjet, UUID idEquipe, UUID idChefProjet, UUID idMembre) {
        chargerEquipeDuChef(idProjet, idEquipe, idChefProjet).retirerMembre(idMembre);
    }

    private Equipe chargerEquipeDuChef(UUID idProjet, UUID idEquipe, UUID idChefProjet) {
        projetService.chargerProjetDuChef(idProjet, idChefProjet);
        // Le verrou évite deux modifications simultanées de la collection des membres.
        return equipeRepository.findByIdEquipeAndProjet_IdProjet(idEquipe, idProjet)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Équipe introuvable"));
    }

    public record EquipeVue(UUID idEquipe, String nom, List<UUID> membres) {

        private static EquipeVue depuis(Equipe equipe) {
            return new EquipeVue(equipe.getIdEquipe(), equipe.getNom(), equipe.getMembres().stream().sorted().toList());
        }
    }
}
