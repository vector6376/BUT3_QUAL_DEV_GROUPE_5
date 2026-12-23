# Référence T0 du Sprint 2

Relevé effectué le 23/12/2026 avant les modifications du Sprint 2.

## Référence Git

- Commit mesuré : `23112d7`
- `origin/main` pointe sur ce commit. Le checkout local était sur `dev`, au même commit que `origin/main`.
- La branche locale `main` était en retard de sept commits ; elle n'a pas servi au relevé.

## Tests et couverture locale

Commande exécutée : `mvn clean test jacoco:report`

| Indicateur | Valeur T0 |
|---|---:|
| Tests exécutés | 58 |
| Tests réussis | 58 |
| Échecs | 0 |
| Erreurs | 0 |
| Instructions couvertes | 74,4 % (1 376 / 1 850) |
| Branches couvertes | 72,8 % (147 / 202) |
| Lignes couvertes | 76,8 % (324 / 422) |
| Méthodes couvertes | 72,7 % (80 / 110) |

Le rapport JaCoCo est dans `target/site/jacoco/index.html`.

## SonarQube Cloud

Mesures globales de `main`, analyse du 30/11/2026 sur le commit `23112d7`.

| Indicateur | Valeur T0 |
|---|---:|
| Couverture | 75,5 % |
| Duplication | 0,0 % |
| Dette technique | 0 |
| Ratio de dette | 0,0 % |
| Fiabilité | A, 0 problème ouvert |
| Sécurité | A, 0 problème ouvert |
| Maintenabilité | A, 0 problème ouvert |
| Security Hotspots | 0 |
| Quality Gate | Passed |

Le tableau SonarCloud indiquait 911 lignes de code. Le projet est privé. Le secret GitHub `SONAR_TOKEN` existe. Aucun fichier `sonar-project.properties` n'était présent. Le POM contenait une clé Sonar différente de celle fournie par le workflow `ci.yml`.

## GitHub Actions et règles de branche

Les deux workflows ont réussi sur `main` au commit `23112d7`, le 30/11/2026 vers 10:45 UTC :

- `CI Java - SonarQube Cloud` : succès ; le journal Sonar indique `QUALITY GATE STATUS: PASSED`.
- `Java CI with Maven` : succès.

Deux workflows compilent donc le projet. `ci.yml` lance aussi l'analyse SonarCloud. `maven.yml` contient `branch` au singulier dans son filtre `push`.

La lecture du réglage de protection de `main` a renvoyé 404. La liste des rulesets GitHub a renvoyé 403 avec le message indiquant qu'un dépôt privé nécessite GitHub Pro pour cette fonctionnalité.

## Bilan Sprint 1 et reste à faire

- Vélocité prévue : 44 points, dont 43 engagés.
- Vélocité réelle déclarée dans le document de sprint : 43 points.
- User Stories non réalisées ou partielles : aucune déclarée.
- Reste fonctionnel reporté : 0 point. Les tests de classes héritées, la documentation, l'UML, la CI et l'analyse qualité restent à traiter dans le Sprint 2 ; leur charge doit être estimée dans le backlog.
