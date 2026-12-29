package E5a.groupe.SIGL.projets.service.repository;

import E5a.groupe.SIGL.projets.service.model.Affectation;
import E5a.groupe.SIGL.projets.service.model.EtatAffectation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AffectationRepository extends JpaRepository<Affectation, UUID> {

    Optional<Affectation> findByIdAffectationAndProjet_IdProjet(UUID idAffectation, UUID idProjet);

    @Query("""
            select a from Affectation a
            where a.idApprenti = :idApprenti and a.etat <> :etatExclu
              and a.dateDebut <= :fin and a.dateFin >= :debut
            """)
    List<Affectation> trouverSurLaPeriode(UUID idApprenti, EtatAffectation etatExclu, LocalDate debut, LocalDate fin);

    // PostgreSQL libère ce verrou automatiquement à la fin de la transaction.
    @Query(value = "select 1 from pg_advisory_xact_lock(534701, :cleApprenti)", nativeQuery = true)
    int verrouillerAffectations(int cleApprenti);
}
