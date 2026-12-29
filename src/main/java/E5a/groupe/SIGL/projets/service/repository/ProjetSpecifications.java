package E5a.groupe.SIGL.projets.service.repository;

import E5a.groupe.SIGL.projets.service.model.Equipe;
import E5a.groupe.SIGL.projets.service.model.Projet;
import E5a.groupe.SIGL.projets.service.model.VisibiliteProjet;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;
import java.util.UUID;

public final class ProjetSpecifications {

    private ProjetSpecifications() {
    }

    public static Specification<Projet> visiblePar(UUID idUtilisateur) {
        return (projet, requete, cb) -> {
            Subquery<Integer> equipeMembre = requete.subquery(Integer.class);
            Root<Equipe> equipe = equipeMembre.from(Equipe.class);
            equipeMembre.select(cb.literal(1)).where(
                    cb.equal(equipe.get("projet"), projet), cb.isMember(idUtilisateur, equipe.get("membres")));

            return cb.or(
                    cb.equal(projet.get("idChefProjet"), idUtilisateur),
                    cb.equal(projet.get("visibilite"), VisibiliteProjet.PUBLIC_INTERNE),
                    cb.and(cb.equal(projet.get("visibilite"), VisibiliteProjet.RESTREINT), cb.exists(equipeMembre)));
        };
    }

    public static Specification<Projet> nomContient(String recherche) {
        String fragment = recherche.strip().toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return (projet, requete, cb) -> cb.like(cb.lower(projet.get("nom")), "%" + fragment + "%", '!');
    }
}
