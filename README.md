# service-projets

Le service gère les projets, les équipes et les affectations d’apprentis. Il utilise sa propre base PostgreSQL. Il échange les identifiants des utilisateurs avec les autres services sous forme d’UUID Keycloak.

## Configuration locale

Le service écoute sur le port `8082`. Le Compose local expose la base `projets_db` sur le port `5434`.

| Variable | Usage |
| --- | --- |
| `PROJETS_DB_USER` et `PROJETS_DB_PASSWORD` | Identifiants PostgreSQL de l’environnement local |
| `SPRING_DATASOURCE_URL` | Adresse JDBC si la base n’est pas à `localhost:5434/projets_db` |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI` | Émetteur du realm Keycloak de l’équipe |
| `SIGL_APPRENTIS_BASE_URL` | Adresse du service Apprentis ou de sa passerelle pour C06 et M02 |

Depuis `backend1`, démarrer la base avec `docker compose up -d db-projets`. Renseigner les variables dans le terminal qui lance `mvn spring-boot:run` depuis `projets-service`.

## Routes

Toutes les routes attendent un jeton Bearer. Le service lit l’UUID du compte dans `sub` et les rôles dans `realm_access.roles`.

| Issue | Route | Accès |
| --- | --- | --- |
| C01 | `POST /api/projets` | Chef de projet (`CP`) |
| C02 | `PATCH /api/projets/{idProjet}/visibilite` | Chef du projet |
| C03 | `POST` ou `GET /api/projets/{idProjet}/equipes` | Chef du projet |
| C03 | `PUT` ou `DELETE /api/projets/{idProjet}/equipes/{idEquipe}/membres/{idMembre}` | Chef du projet |
| L01 | `GET /api/projets?recherche=…&page=0&taille=20` et `GET /api/projets/{idProjet}` | Rôles internes, selon la visibilité |
| C06 | `GET /api/projets/{idProjet}/affectations/apercu?idApprenti=…&debut=…&fin=…` et `POST /api/projets/{idProjet}/affectations` | Chef du projet ou administrateur (`ADMIN`) |
| M02 | `PATCH /api/projets/{idProjet}/affectations/{idAffectation}/decision` | Maître (`MA`) de l’apprenti concerné |

C01 accepte `nom`, `description`, `client`, `dateDebut`, `dateFin` et `visibilite`. Les dates sont au format `AAAA-MM-JJ`. Le projet commence en `BROUILLON` et sa visibilité vaut `RESTREINT` par défaut. C02 accepte `PUBLIC_INTERNE`, `RESTREINT` et `CONFIDENTIEL`. Actuellement, un projet restreint est visible par son chef et les membres de ses équipes. Un projet confidentiel est visible par son chef jusqu’au raccordement des droits nominatifs d’A06.

C06 accepte `idApprenti`, `role`, `taux` (un entier de 1 à 100), `dateDebut` et `dateFin`. Le service contrôle le contrat et les dates du projet. Les périodes de cours et d’examen sont signalées dans les avertissements. Le taux total est plafonné à 100 % chaque jour pour les affectations proposées ou validées. M02 reçoit `decision` avec la valeur `VALIDER` ou `REFUSER`.

## Raccordements d’équipe

C06 lit le calendrier via `GET /api/apprentis/{idApprenti}/calendrier?debut=…&fin=…`. C06 et M02 attendent aussi `GET /api/apprentis/{idApprenti}` avec `idApprenti`, `dateDebutContrat`, `dateFinContrat`, `archive` et `idMaitreApprentissage`. Le service transmet le jeton de l’appelant. Le contrat de profil et ses droits d’accès restent à aligner avec le service Apprentis.

Les avertissements associés à un jalon précis dépendent de C05. L’envoi de l’événement `ApprentiAffecté` à Notifications reste à intégrer avec l’équipe. Le nom des rôles et les accès seront vérifiés avec le realm de l’équipe pendant la recette.
