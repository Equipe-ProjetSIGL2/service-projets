package E5a.groupe.SIGL.projets.service.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "equipe")
public class Equipe {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idEquipe;

    @Column(nullable = false, length = 150)
    private String nom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_projet", nullable = false)
    private Projet projet;

    // L'identité des membres est gérée par Keycloak. On conserve leur UUID.
    @ElementCollection
    @CollectionTable(name = "equipe_membre", joinColumns = @JoinColumn(name = "id_equipe"),
            uniqueConstraints = @UniqueConstraint(columnNames = {"id_equipe", "id_membre"}))
    @Column(name = "id_membre", nullable = false)
    private Set<UUID> membres = new HashSet<>();

    protected Equipe() {
    }

    public Equipe(Projet projet, String nom) {
        String nomNormalise = nom == null ? "" : nom.strip();
        if (nomNormalise.isEmpty() || nomNormalise.length() > 150) {
            throw new IllegalArgumentException("Le nom de l'équipe doit contenir entre 1 et 150 caractères");
        }
        this.projet = projet;
        this.nom = nomNormalise;
    }

    public UUID getIdEquipe() {
        return idEquipe;
    }

    public String getNom() {
        return nom;
    }

    public Set<UUID> getMembres() {
        return Set.copyOf(membres);
    }

    public void ajouterMembre(UUID idMembre) {
        membres.add(idMembre);
    }

    public void retirerMembre(UUID idMembre) {
        membres.remove(idMembre);
    }
}
