package E5a.groupe.SIGL.projets.service.repository;

import E5a.groupe.SIGL.projets.service.model.Equipe;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EquipeRepository extends JpaRepository<Equipe, UUID> {

    List<Equipe> findAllByProjet_IdProjetOrderByNomAscIdEquipeAsc(UUID idProjet);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Equipe> findByIdEquipeAndProjet_IdProjet(UUID idEquipe, UUID idProjet);
}
