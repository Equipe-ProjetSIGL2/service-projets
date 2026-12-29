package E5a.groupe.SIGL.projets.service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "projet")
public class Projet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idProjet;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(columnDefinition = "text")
    private String description;

    @Column(length = 150)
    private String client;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VisibiliteProjet visibilite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EtatProjet etat;

    // L'identité du chef de projet est gérée hors de la base du service Projets.
    @Column(nullable = false)
    private UUID idChefProjet;

    protected Projet() {
    }

    public Projet(
            String nom,
            String description,
            String client,
            LocalDate dateDebut,
            LocalDate dateFin,
            VisibiliteProjet visibilite,
            UUID idChefProjet) {
        String nomNormalise = nom == null ? "" : nom.strip();
        if (nomNormalise.isEmpty() || nomNormalise.length() > 150) {
            throw new IllegalArgumentException("Le nom du projet doit contenir entre 1 et 150 caractères");
        }
        String clientNormalise = client == null ? "" : client.strip();
        if (clientNormalise.isEmpty() || clientNormalise.length() > 150) {
            throw new IllegalArgumentException("Le nom du client doit contenir entre 1 et 150 caractères");
        }
        if (dateDebut == null || dateFin == null || !dateDebut.isBefore(dateFin)) {
            throw new IllegalArgumentException("La date de début du projet doit précéder sa date de fin");
        }
        if (idChefProjet == null) {
            throw new IllegalArgumentException("L'identifiant du chef de projet est obligatoire");
        }

        this.nom = nomNormalise;
        this.description = description;
        this.client = clientNormalise;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.visibilite = visibilite == null ? VisibiliteProjet.RESTREINT : visibilite;
        this.etat = EtatProjet.BROUILLON;
        this.idChefProjet = idChefProjet;
    }

    public UUID getIdProjet() {
        return idProjet;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public String getClient() {
        return client;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public VisibiliteProjet getVisibilite() {
        return visibilite;
    }

    public void modifierVisibilite(VisibiliteProjet visibilite) {
        if (visibilite == null) {
            throw new IllegalArgumentException("Le niveau de visibilité est obligatoire");
        }
        this.visibilite = visibilite;
    }

    public EtatProjet getEtat() {
        return etat;
    }

    public UUID getIdChefProjet() {
        return idChefProjet;
    }
}
