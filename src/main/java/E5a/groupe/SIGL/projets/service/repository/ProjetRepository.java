package E5a.groupe.SIGL.projets.service.repository;

import E5a.groupe.SIGL.projets.service.model.Projet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface ProjetRepository extends JpaRepository<Projet, UUID>, JpaSpecificationExecutor<Projet> {

    Optional<Projet> findByIdProjetAndIdChefProjet(UUID idProjet, UUID idChefProjet);
}
