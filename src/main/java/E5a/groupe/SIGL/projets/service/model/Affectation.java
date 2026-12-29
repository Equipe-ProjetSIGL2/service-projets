package E5a.groupe.SIGL.projets.service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "affectation", indexes = @Index(name = "idx_affectation_apprenti", columnList = "id_apprenti"))
public class Affectation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idAffectation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_projet", nullable = false)
    private Projet projet;

    // L'apprenti appartient à un autre service et est référencé par son UUID.
    @Column(name = "id_apprenti", nullable = false)
    private UUID idApprenti;

    @Column(nullable = false, length = 150)
    private String role;

    @Column(nullable = false)
    private int taux;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EtatAffectation etat;

    protected Affectation() {
    }

    public Affectation(Projet projet, UUID idApprenti, String role, int taux, LocalDate dateDebut, LocalDate dateFin) {
        String roleNormalise = role == null ? "" : role.strip();
        if (roleNormalise.isEmpty() || roleNormalise.length() > 150) {
            throw new IllegalArgumentException("Le rôle doit contenir entre 1 et 150 caractères");
        }
        if (taux < 1 || taux > 100) {
            throw new IllegalArgumentException("Le taux doit être compris entre 1 et 100 %");
        }
        this.projet = projet;
        this.idApprenti = idApprenti;
        this.role = roleNormalise;
        this.taux = taux;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.etat = EtatAffectation.PROPOSEE;
    }

    public UUID getIdAffectation() {
        return idAffectation;
    }

    public UUID getIdApprenti() {
        return idApprenti;
    }

    public String getRole() {
        return role;
    }

    public int getTaux() {
        return taux;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public EtatAffectation getEtat() {
        return etat;
    }

    public boolean enregistrerDecision(boolean validation) {
        EtatAffectation decision = validation ? EtatAffectation.VALIDEE : EtatAffectation.REFUSEE;
        if (etat == EtatAffectation.PROPOSEE) {
            etat = decision;
        }
        return etat == decision;
    }
}
