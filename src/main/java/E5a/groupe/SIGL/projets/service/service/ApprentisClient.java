package E5a.groupe.SIGL.projets.service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Component
public class ApprentisClient {

    private static final ParameterizedTypeReference<List<PeriodeCalendrier>> TYPE_CALENDRIER =
            new ParameterizedTypeReference<>() {};

    private final String baseUrl;
    private final RestClient client;

    public ApprentisClient(@Value("${sigl.apprentis.base-url:${SIGL_APPRENTIS_BASE_URL:}}") String baseUrl) {
        this.baseUrl = baseUrl.strip();
        if (!this.baseUrl.isEmpty()) {
            URI adresse = URI.create(this.baseUrl);
            if (!("http".equalsIgnoreCase(adresse.getScheme()) || "https".equalsIgnoreCase(adresse.getScheme()))
                    || adresse.getHost() == null || adresse.getUserInfo() != null
                    || adresse.getQuery() != null || adresse.getFragment() != null) {
                throw new IllegalArgumentException("L'adresse du service Apprentis doit être une URL HTTP valide");
            }
        }
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        JdkClientHttpRequestFactory requetes = new JdkClientHttpRequestFactory(http);
        requetes.setReadTimeout(Duration.ofSeconds(3));
        this.client = RestClient.builder().baseUrl(this.baseUrl).requestFactory(requetes).build();
    }

    public ProfilApprenti lireProfil(UUID idApprenti, String jeton) {
        ProfilApprenti profil = obtenir(() -> client.get().uri("/api/apprentis/{id}", idApprenti)
                .headers(entetes -> entetes.setBearerAuth(jeton)).retrieve().body(ProfilApprenti.class));
        if (!idApprenti.equals(profil.idApprenti()) || profil.dateDebutContrat() == null
                || profil.dateFinContrat() == null || profil.dateFinContrat().isBefore(profil.dateDebutContrat())) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Profil apprenti incomplet ou invalide");
        }
        return profil;
    }

    public List<PeriodeCalendrier> lireCalendrier(UUID idApprenti, LocalDate debut, LocalDate fin, String jeton) {
        List<PeriodeCalendrier> periodes = obtenir(() -> client.get().uri(url -> url
                        .path("/api/apprentis/{id}/calendrier").queryParam("debut", debut).queryParam("fin", fin)
                        .build(idApprenti))
                .headers(entetes -> entetes.setBearerAuth(jeton)).retrieve().body(TYPE_CALENDRIER));
        if (periodes.stream().anyMatch(periode -> periode == null || periode.type() == null
                || periode.dateDebut() == null || periode.dateFin() == null
                || periode.dateFin().isBefore(periode.dateDebut()))) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Calendrier apprenti invalide");
        }
        return periodes;
    }

    private <T> T obtenir(Supplier<T> requete) {
        if (baseUrl.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Adresse du service Apprentis manquante");
        }
        try {
            T resultat = requete.get();
            if (resultat == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Réponse du service Apprentis vide");
            }
            return resultat;
        } catch (RestClientResponseException erreur) {
            if (erreur.getStatusCode().value() == 404) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil ou calendrier de l'apprenti introuvable");
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Erreur du service Apprentis", erreur);
        } catch (RestClientException erreur) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Service Apprentis indisponible", erreur);
        }
    }

    public record ProfilApprenti(UUID idApprenti, LocalDate dateDebutContrat, LocalDate dateFinContrat,
                                 UUID idMaitreApprentissage, Boolean archive) {
    }

    public record PeriodeCalendrier(String type, String libelle, LocalDate dateDebut, LocalDate dateFin) {
    }
}
