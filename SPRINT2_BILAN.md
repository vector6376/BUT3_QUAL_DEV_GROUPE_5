# Bilan des Sprints 1 et 2

## Où on en est

On est partis de `dev` au commit `89cb16a`. Les mesures ci-dessous incluent les changements de la branche `feat/bilan-qualite-sprint2`. Il reste à faire relire cette branche et à intégrer les derniers changements dans `main`.

## Bilan Agile

Au Sprint 1, on avait prévu une capacité de 44 points et engagé 43 points. Les 11 US ont été terminées et validées. On a donc fait 43 points, avec 0 point de RAF sur les US. Les tâches de qualité, de conception et de CI ont été reprises au Sprint 2.

Au Sprint 2, la capacité prévue est de 43 points. On a engagé 42 points et gardé 1 point de marge. Pour la vélocité réelle, on compte seulement les US terminées et validées.

| US | Points | État |
|---|---:|---|
| US12 | 2 | Relevé T0 et bilan S1 dans `main`, PR 6 |
| US13 | 2 | CI et JaCoCo dans `main`, PR 6 |
| US14 | 3 | Architecture et UML dans `main`, PR 7, 8 et 11 |
| US15 | 3 | Lecture du fichier dans `main`, PR 13 |
| US16 | 5 | Interprétation et démonstrations dans `main`, PR 13 |
| US17 | 3 | Factory et choix de conception dans `main`, PR 11 |
| US18 | 8 | Exécution dans `main`, compléments de la PR 14 dans `dev` |
| US19 | 3 | Tests de lecture et syntaxe dans `main`, complétés sur cette branche |
| US20 | 3 | Cas d’exécution et tests dans `dev`, PR 14 et 15 |
| US21 | 6 | Couverture mesurée en local, résultats globaux à confirmer |
| US22 | 2 | README ajouté sur cette branche, validation en équipe à terminer |
| US23 | 2 | Bilan rédigé sur cette branche, fusion et validation à faire |

Les US12 à US17 et US19 sont présentes dans `main`. Elles représentent 21 points. Si l’équipe valide tous leurs critères de fin, la vélocité sera de 21 points et le RAF de 21 points sur les 42 engagés. Les US18, US20, US21, US22 et US23 restent à valider.

Le principal écart vient des derniers changements encore dans `dev` et sur cette branche. Il faut les intégrer, vérifier les résultats et valider les US avec l’équipe. Les difficultés rencontrées et les disponibilités de chacun restent à compléter avec l’équipe.

## Comparaison des 14 indicateurs

| Indicateur | Fin du Sprint 1 | Sprint 2 | Évolution |
|---|---|---|---|
| Vélocité prévisionnelle | 44 pts de capacité | 43 pts de capacité, 42 engagés | −1 pt de capacité |
| Vélocité réelle | 43 pts | À valider | Après validation des US |
| RAF en points d’effort | 0 pt pour les US | 21 pts si les US indiquées plus haut sont validées | À confirmer |
| Nombre de tests unitaires | 58 | 190 en local | +132 |
| Nombre de tests en échec | 0 | 0 en local | Stable |
| Couverture du code | 74,4 % JaCoCo, instructions | 88,5 % JaCoCo, instructions | +14,1 points |
| Duplication du code | 0,0 % globale sur Sonar | 0,0 % sur le code nouveau de la PR 16 | Périmètres différents |
| Dette technique | Collision `FileReader` et refactoring `ReadFile` identifiés, dette Sonar 0 | `LecteurFichier` remplace `FileReader`, `ReadFile` utilise le lecteur, dette Sonar globale à relever | Refactoring fait |
| Problèmes de fiabilité | Note A, 0 problème ouvert sur Sonar | 0 nouvelle anomalie sur la PR 16, note globale à relever | Périmètres différents |
| Problèmes de maintenabilité | Note A, 0 problème ouvert sur Sonar | 0 nouvelle anomalie sur la PR 16, note globale à relever | Périmètres différents |
| Problèmes de sécurité | Voir le relevé T0 | À compléter | À relever |
| Security Hotspots non examinés | Voir le relevé T0 | À compléter | À relever |
| Quality Gate | Passed sur `main` au T0 | Passed sur la PR 16, commit `e413551` | Périmètres différents |
| État du pipeline CI | Succès sur `main` au T0 | Succès sur la PR 16, commit `e413551` | CI verte |

La couverture Sonar globale était de 75,5 % au T0. Sur la PR 16, elle est de 91,1 % pour le code nouveau. Il faudra relever la couverture globale après intégration pour comparer les deux sprints.

On a lancé `mvn -B clean verify` en local. Les 190 tests passent. Dans `target/site/jacoco/jacoco.xml`, JaCoCo indique 83,9 % sur les branches et 90,2 % sur les lignes. Les chiffres de départ sont dans le [relevé T0](SPRINT2_T0.md). Les résultats de la PR sont dans les [checks de la PR 16](https://github.com/vector6376/BUT3_QUAL_DEV_GROUPE_5/pull/16/checks).

## Qualité et améliorations

On a ajouté des tests pour la grille 3D, les en-têtes, les déplacements de l’aspirateur et le lancement d’un fichier. Un périmètre avec une altitude minimale négative renvoie maintenant une erreur de format avec le numéro de ligne.

La couverture des lignes atteint 96,8 % pour `LecteurFichier`, 100 % pour `RobotManager` et `DeplacementRapide`, et 86,7 % pour `DeplacementAspirateur`. `ReadFile` et `DemarreTondeuse` restent à 0 %. Ce sont les anciens points d’entrée de démonstration. Le nouveau lanceur est testé avec un drone, une tondeuse en mode rapide et un fichier absent.

Sur la PR 16, la couverture du code nouveau est passée de 73,3 % à 91,1 % après l’ajout de tests. La Quality Gate passe et Sonar indique 0 nouvelle anomalie. Les résultats globaux restent à relever sur la version intégrée.

Les [notes de revue](docs/revues-sprint2.md) regroupent les points relevés après la fusion des PR 14 et 15.

## Reste à faire

- Faire relire la PR 16 et intégrer les derniers changements dans `main`.
- Valider les US avec l’équipe, puis mettre à jour la vélocité et le RAF dans Trello et dans ce bilan.
- Relever les résultats Sonar globaux après intégration et expliquer les écarts éventuels.
- Terminer les points restants de l’US22 et garder les preuves des revues avant fusion.
