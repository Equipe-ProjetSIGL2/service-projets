package E5a.groupe.SIGL.projets.service.service;

import E5a.groupe.SIGL.projets.service.model.Affectation;
import E5a.groupe.SIGL.projets.service.model.EtatAffectation;
import E5a.groupe.SIGL.projets.service.model.Projet;
import E5a.groupe.SIGL.projets.service.repository.AffectationRepository;
import E5a.groupe.SIGL.projets.service.service.ApprentisClient.PeriodeCalendrier;
import E5a.groupe.SIGL.projets.service.service.ApprentisClient.ProfilApprenti;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;

@Service
public class AffectationService {

    private final AffectationRepository affectationRepository;
    private final ProjetService projetService;
    private final ApprentisClient apprentisClient;
    private final TransactionTemplate transaction;

    public AffectationService(AffectationRepository affectationRepository, ProjetService projetService,
            ApprentisClient apprentisClient, PlatformTransactionManager gestionnaireTransactions) {
        this.affectationRepository = affectationRepository;
        this.projetService = projetService;
        this.apprentisClient = apprentisClient;
        this.transaction = new TransactionTemplate(gestionnaireTransactions);
    }

    public List<PeriodeCalendrier> previsualiser(UUID idProjet, AuteurAffectation auteur, UUID idApprenti,
            LocalDate debut, LocalDate fin) {
        Projet projet = chargerProjetPourAffectation(idProjet, auteur);
        verifierPeriodeProjet(projet, debut, fin);
        ProfilApprenti profil = apprentisClient.lireProfil(idApprenti, auteur.jeton());
        if (Boolean.TRUE.equals(profil.archive())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le dossier de l'apprenti est archivé");
        }
        if (debut.isBefore(profil.dateDebutContrat()) || fin.isAfter(profil.dateFinContrat())) {
            throw new IllegalArgumentException("L'affectation doit rester dans la période du contrat de l'apprenti");
        }
        return apprentisClient.lireCalendrier(idApprenti, debut, fin, auteur.jeton()).stream()
                .filter(p -> "COURS".equals(p.type()) || "EXAMEN".equals(p.type()))
                .filter(p -> !p.dateDebut().isAfter(fin) && !p.dateFin().isBefore(debut))
                .toList();
    }

    public AffectationVue creer(UUID idProjet, AuteurAffectation auteur, UUID idApprenti, String role, int taux,
            LocalDate debut, LocalDate fin) {
        List<PeriodeCalendrier> avertissements = previsualiser(idProjet, auteur, idApprenti, debut, fin);
        // Les appels HTTP précèdent le verrou. La lecture des taux et l'écriture se font sous le même verrou.
        return transaction.execute(statut -> {
            Projet projet = chargerProjetPourAffectation(idProjet, auteur);
            verifierPeriodeProjet(projet, debut, fin);
            Affectation affectation = new Affectation(projet, idApprenti, role, taux, debut, fin);
            affectationRepository.verrouillerAffectations(idApprenti.hashCode());
            verifierTaux(idApprenti, taux, debut, fin);
            return AffectationVue.depuis(affectationRepository.save(affectation), avertissements);
        });
    }

    public DecisionVue decider(UUID idProjet, UUID idAffectation, UUID idMaitre, boolean validation, String jeton) {
        UUID idApprenti = chargerAffectation(idProjet, idAffectation).getIdApprenti();
        ProfilApprenti profil = apprentisClient.lireProfil(idApprenti, jeton);
        if (!idMaitre.equals(profil.idMaitreApprentissage())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Affectation introuvable pour ce maître");
        }

        return transaction.execute(statut -> {
            affectationRepository.verrouillerAffectations(idApprenti.hashCode());
            Affectation affectation = chargerAffectation(idProjet, idAffectation);
            if (!affectation.enregistrerDecision(validation)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Une autre décision est déjà enregistrée");
            }
            return new DecisionVue(affectation.getIdAffectation(), affectation.getEtat());
        });
    }

    private Affectation chargerAffectation(UUID idProjet, UUID idAffectation) {
        return affectationRepository.findByIdAffectationAndProjet_IdProjet(idAffectation, idProjet)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Affectation introuvable"));
    }

    private Projet chargerProjetPourAffectation(UUID idProjet, AuteurAffectation auteur) {
        return auteur.administrateur() ? projetService.chargerProjet(idProjet)
                : projetService.chargerProjetDuChef(idProjet, auteur.id());
    }

    private static void verifierPeriodeProjet(Projet projet, LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null || debut.isAfter(fin)) {
            throw new IllegalArgumentException("Les dates de l'affectation sont invalides");
        }
        if (debut.isBefore(projet.getDateDebut()) || fin.isAfter(projet.getDateFin())) {
            throw new IllegalArgumentException("L'affectation doit rester dans la période du projet");
        }
    }

    private void verifierTaux(UUID idApprenti, int taux, LocalDate debut, LocalDate fin) {
        TreeMap<LocalDate, Integer> variations = new TreeMap<>();
        for (Affectation enCours : affectationRepository.trouverSurLaPeriode(
                idApprenti, EtatAffectation.REFUSEE, debut, fin)) {
            LocalDate debutCommun = enCours.getDateDebut().isBefore(debut) ? debut : enCours.getDateDebut();
            variations.merge(debutCommun, enCours.getTaux(), Integer::sum);
            if (enCours.getDateFin().isBefore(fin)) {
                // La fin est incluse. Le taux sort du cumul le lendemain.
                variations.merge(enCours.getDateFin().plusDays(1), -enCours.getTaux(), Integer::sum);
            }
        }
        int cumul = taux;
        for (int variation : variations.values()) {
            cumul += variation;
            if (cumul > 100) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Taux total supérieur à 100 %");
            }
        }
    }

    public record AuteurAffectation(UUID id, boolean administrateur, String jeton) {
    }

    public record DecisionVue(UUID idAffectation, EtatAffectation etat) {
    }

    public record AffectationVue(UUID idAffectation, UUID idApprenti, String role, int taux,
                                LocalDate dateDebut, LocalDate dateFin, EtatAffectation etat,
                                List<PeriodeCalendrier> avertissements) {

        private static AffectationVue depuis(Affectation affectation, List<PeriodeCalendrier> avertissements) {
            return new AffectationVue(affectation.getIdAffectation(), affectation.getIdApprenti(), affectation.getRole(),
                    affectation.getTaux(), affectation.getDateDebut(), affectation.getDateFin(), affectation.getEtat(),
                    avertissements);
        }
    }
}
