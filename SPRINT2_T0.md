# Référence T0 du Sprint 2

On a fait ce relevé le 23/12/2026, avant les modifications du Sprint 2.

## Référence Git

- Commit mesuré : `23112d7`
- Au moment du relevé, `dev` et `origin/main` étaient sur ce commit.
- Le `main` local avait sept commits de retard. On a donc fait le relevé depuis `dev`.

## Tests et couverture locale

On a lancé `mvn clean test jacoco:report`.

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

Les mesures portent sur tout `main`. L’analyse date du 30/11/2026, au commit `23112d7`.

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

SonarCloud indiquait 911 lignes de code. Le projet était privé et le secret GitHub `SONAR_TOKEN` était présent. Il manquait le fichier `sonar-project.properties`. La clé Sonar du POM était différente de celle du workflow `ci.yml`.

## GitHub Actions et règles de branche

Les deux workflows sont passés sur `main` au commit `23112d7`, le 30/11/2026 vers 10:45 UTC.

- `CI Java - SonarQube Cloud` : succès ; le journal Sonar indique `QUALITY GATE STATUS: PASSED`.
- `Java CI with Maven` : succès.

Les deux workflows compilent le projet. `ci.yml` lance aussi SonarCloud. Dans `maven.yml`, le filtre `push` utilise `branch` au singulier.

La lecture du réglage de protection de `main` a renvoyé 404. La liste des rulesets GitHub a renvoyé 403 avec le message indiquant qu'un dépôt privé nécessite GitHub Pro pour cette fonctionnalité.

## Bilan Sprint 1

### Vélocité du Sprint 1

- On avait une capacité de 44 points, dont 43 engagés sur les US1 à US11 et 1 point de marge.
- Les 11 US ont été développées, testées et validées sur `main`.
- Le total fait 1 + 5 + 8 + 5 + 3 + 5 + 2 + 1 + 3 + 8 + 2 = 43 points.
- On a donc tenu les 43 points prévus, soit 97,7 % de la capacité. La marge est restée disponible.
- Le découpage en 29 tâches et le Planning Poker nous ont aidés à répartir la charge, avec 10 à 11 points par personne.
- Aucun blocage n’a empêché la livraison. Il a surtout fallu se coordonner sur l’US6 et garder les anciens tests au vert pendant l’intégration de Strategy et de la CI.

### Reste à faire

- US non faites ou partielles : 0 point.
- Tests : il restait des classes peu ou pas couvertes dans `dao/`, `start/`, `RobotManager`, `DeplacementAspirateur` et `DeplacementRapide`.
- Anomalies : aucun problème bloquant n’était ouvert sur les fonctions livrées.
- Conception : mettre à jour les UML et décider comment garder `Aspirateur` et `DeplacementAspirateur`.
- Dette technique : régler la collision entre `dao/FileReader.java` et `java.io.FileReader`, puis revoir `start/ReadFile.java`.
- Qualité et CI : compléter le README, ajouter JaCoCo et SonarQube Cloud à la CI, vérifier la Quality Gate et faire les revues sur les PR.

On a repris ces tâches dans le backlog du Sprint 2, surtout dans les US13, US14, US15, US17, US21 et US22.

## Capacités et limites des robots — décision de conception

Voici les comportements relevés sur la branche de travail à la fin du Sprint 1 et le choix retenu pour l’aspirateur.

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
