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

## Bilan Sprint 1

### Détermination de la vélocité réelle de l'équipe

- Rappel de la vélocité prévisionnelle : la capacité prévisionnelle du Sprint 1 était fixée à 44 points, dont 43 points engagés sur 11 User Stories (US1 à US11) et 1 point de marge.
- User Stories entièrement réalisées, testées et validées : les 11 User Stories (US1 à US11) ont été développées, testées et validées sur la branche principale.
- Calcul de la vélocité réelle : 1 + 5 + 8 + 5 + 3 + 5 + 2 + 1 + 3 + 8 + 2 = 43.
- Comparaison avec le prévisionnel : la vélocité réelle correspond exactement aux 43 points engagés, soit 97,7 % de la capacité maximale de 44 points (la marge de 1 point n’a pas été consommée).
- Analyse et explication des écarts : aucun écart négatif n’est à signaler sur le périmètre engagé. Le découpage initial en 29 tâches réparties équitablement entre les 4 membres (10 à 11 pts chacun) et l’estimation par Planning Poker ont permis de tenir la charge prévue.
- Difficultés rencontrées : aucune difficulté bloquante n’a empêché la livraison des fonctionnalités. Les principaux points de vigilance ont porté sur la coordination autour des tâches partagées (ex. US6 répartie sur plusieurs membres avec la tâche T17) et le maintien de la non-régression lors de l’intégration du pattern Strategy et de la CI.

### Détermination du reste à faire (RAF) :

- User Stories non réalisées : aucune (0 pt).
- User Stories partiellement réalisées : aucune (0 pt).
- Fonctionnalités restant à tester : des classes existantes héritées du dépôt restent sans couverture de tests à l’issue du Sprint 1 (dao/, start/, RobotManager, DeplacementAspirateur et DeplacementRapide).
- Anomalies restant à corriger : aucune anomalie bloquante ouverte sur le périmètre livré du Sprint 1.
- Travaux de conception restant à finaliser : mise à jour des diagrammes UML, et décision d’architecture à trancher concernant Aspirateur.java / DeplacementAspirateur.java.
- Dette technique identifiée : collision de nommage entre dao/FileReader.java et java.io.FileReader, ainsi que refactoring de start/ReadFile.java.
- Travaux liés à la qualité du code et à l’intégration continue : création d’un README.md complet à la racine du dépôt (seul README-STRATEGY.md est présent), intégration du rapport JaCoCo et de l’analyse SonarQube Cloud dans la CI avec vérification de la Quality Gate, et systématisation des revues de code via Pull Request.
- Intégration dans le Sprint 2 : aucun point de fonctionnalité du Sprint 1 n’est à reporter. En revanche, les travaux de tests, de dette technique, de conception et de qualité identifiés ci-dessus sont directement intégrés dans le backlog du Sprint 2 (notamment via US13, US14, US15, US17, US21 et US22). 

<<<<<<< HEAD
## Capacités et limites des robots — décision de conception

Cette section décrit les comportements implémentés sur la branche `Lilian` au moment de la rédaction. Elle précise la décision concernant `Aspirateur` et `DeplacementAspirateur`.

### Tondeuse

- La tondeuse évolue sur une grille en deux dimensions et possède une orientation parmi les quatre directions cardinales.
- Les commandes de rotation droite (`D`) et gauche (`G`) changent son orientation sans modifier sa position.
- La commande d’avance (`A`) parcourt une case en mode standard et deux cases en mode rapide. Le mode peut être changé pendant l’exécution.
- Un déplacement dont la destination est hors de la grille échoue avec `DeplacementException` et laisse la position inchangée.
- La stratégie de déplacement ne vérifie pas si la case d’arrivée est un obstacle. La présence d’obstacles dans `Grille` n’empêche donc pas, à elle seule, la tondeuse d’y avancer.

### Drone

- Le drone possède une position en trois dimensions et doit rester dans le `Perimetre` défini par ses bornes X, Y et Z.
- Il peut décoller d’une unité, atterrir à altitude zéro, tourner d’un quart de tour vers la droite et se déplacer horizontalement en conservant son altitude.
- Le déplacement horizontal est autorisé uniquement lorsqu’il est en vol. Une position hors périmètre est refusée.
- Dans l’implémentation actuelle, il n’existe pas de commande de montée ou de descente en vol, de déplacement diagonal ou de vol stationnaire. Le décollage et l’atterrissage sont les seuls changements d’altitude disponibles.
- Le drone ne met pas en œuvre `IRobot` : cette interface expose une position sur une grille 2D (`Case` et `Grille`), ce qui ne représente pas correctement ses coordonnées 3D.

### Aspirateur

- L’aspirateur évolue sur une grille en deux dimensions, possède une orientation cardinale et met en œuvre `IRobot`.
- Sa stratégie dédiée, `DeplacementAspirateur`, conserve les commandes de rotation droite et gauche de la stratégie standard.
- Lors d’une avance, il progresse case par case jusqu’à la case précédant un obstacle ou le bord de la grille. Il ne franchit pas l’obstacle et ne sort pas de la grille.
- L’arrêt devant un obstacle ou le bord est silencieux : la commande ne signale pas d’erreur et la position reste sur la dernière case accessible.
- Contrairement à la tondeuse, l’aspirateur vérifie les obstacles pendant toute sa progression.

### Décision

Nous conservons `Aspirateur` comme un type de robot distinct qui implémente `IRobot`, ainsi que `DeplacementAspirateur` comme stratégie dédiée. L’aspirateur partage avec la tondeuse les notions de grille 2D, de case, d’orientation et de commandes de déplacement ; l’interface commune permet donc de les piloter à travers le même contrat. En revanche, leur règle d’avance reste propre à chaque robot : la tondeuse avance d’une distance liée à son mode, tandis que l’aspirateur avance jusqu’à un obstacle ou au bord.

Le drone reste en dehors de `IRobot` tant que cette interface impose les types `Grille` et `Case`. Le faire entrer dans ce contrat nécessiterait de revoir l’abstraction commune pour représenter une position indépendante du support 2D ou 3D.

=======
>>>>>>> origin/main
