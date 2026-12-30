# Bilan des Sprints 1 et 2

## État du bilan

Ce bilan est provisoire. La branche de travail part de `dev` au commit `89cb16a`. Les mesures locales incluent les modifications de cette branche. Les critères de fin du sprint prévoient une intégration dans `main` et une validation par l’équipe.

## Bilan Agile

Au Sprint 1, la capacité était de 44 points et 43 points étaient engagés. Les 11 US ont été validées pour une vélocité réelle de 43 points. Le RAF des US était de 0 point. Les travaux de qualité, de conception et de CI ont été reportés au Sprint 2.

Au Sprint 2, la capacité prévue est de 43 points, dont 42 engagés et 1 de marge. La vélocité réelle reste à arrêter après validation des critères de fin pour chaque US. Une US partielle compte pour 0 point.

| US | Points | État observé |
|---|---:|---|
| US12 | 2 | Relevé T0 et bilan S1 dans `main`, PR 6 |
| US13 | 2 | CI et JaCoCo dans `main`, PR 6 |
| US14 | 3 | Architecture et UML dans `main`, PR 7, 8 et 11 |
| US15 | 3 | Lecture du fichier dans `main`, PR 13 |
| US16 | 5 | Interprétation et démonstrations dans `main`, PR 13 |
| US17 | 3 | Factory et décision de conception dans `main`, PR 11 |
| US18 | 8 | Exécution présente dans `main`, compléments de la PR 14 dans `dev` |
| US19 | 3 | Tests de lecture et syntaxe dans `main`, PR 13, complétés sur cette branche |
| US20 | 3 | Cas d’exécution et tests complémentaires dans `dev`, PR 14 et 15 |
| US21 | 6 | Couverture locale mesurée, contrôles globaux à confirmer |
| US22 | 2 | README complété sur cette branche, validation d’équipe encore ouverte |
| US23 | 2 | Bilan sur cette branche, intégration et validation encore ouvertes |

Les US12 à US17 et US19 représentent 21 points livrés dans `main` et candidats à la validation. Si leurs critères de fin sont tous validés, elles donnent 21 points réalisés et 21 points de RAF sur les 42 engagés. Ce calcul reste conditionnel. Les US18, US20, US21, US22 et US23 ne sont pas comptées comme terminées ici.

Le principal écart observable concerne l’intégration des derniers compléments de `dev` et de la branche de bilan dans `main`. La coordination des validations et des mesures finales reste nécessaire. Les disponibilités individuelles et les difficultés vécues doivent être confirmées par l’équipe.

## Comparaison des 14 indicateurs

| Indicateur | Fin du Sprint 1 | Sprint 2 | Évolution |
|---|---|---|---|
| Vélocité prévisionnelle | 44 pts de capacité | 43 pts de capacité, 42 engagés | −1 pt de capacité |
| Vélocité réelle | 43 pts | Non arrêtée | À calculer après validation |
| RAF en points d’effort | 0 pt pour les US | 21 pts conditionnels, voir bilan Agile | À confirmer |
| Nombre de tests unitaires | 58 | 190 en local | +132 |
| Nombre de tests en échec | 0 | 0 en local | Stable |
| Couverture du code | 74,4 % JaCoCo, instructions | 88,5 % JaCoCo, instructions | +14,1 points |
| Duplication du code | 0,0 % globale sur Sonar | 0,0 % sur le code nouveau de la PR 15 | Périmètres différents |
| Dette technique | Collision `FileReader` et refactoring `ReadFile` identifiés, dette Sonar 0 | `LecteurFichier` remplace `FileReader`, `ReadFile` utilise le lecteur, dette Sonar globale non relevée | Refactoring réalisé, mesure globale à confirmer |
| Problèmes de fiabilité | Note A, 0 problème ouvert sur Sonar | 0 nouvelle anomalie sur la PR 15, note globale non relevée | Périmètres différents |
| Problèmes de maintenabilité | Note A, 0 problème ouvert sur Sonar | 0 nouvelle anomalie sur la PR 15, note globale non relevée | Périmètres différents |
| Problèmes de sécurité | Voir le relevé T0 | Non renseigné dans ce bilan | Non évaluée |
| Security Hotspots non examinés | Voir le relevé T0 | Non renseigné dans ce bilan | Non évaluée |
| Quality Gate | Passed sur `main` au T0 | Passed sur la PR 15 | Résultat de la branche de travail à confirmer |
| État du pipeline CI | Succès sur `main` au T0 | Succès sur `dev` avant les changements de cette branche | CI de la branche à confirmer |

La couverture Sonar globale au T0 était de 75,5 %. Le contrôle de la PR 15 indique 100,0 % de couverture sur le code nouveau. Ces valeurs ne se comparent pas directement. Les mesures globales Sonar du Sprint 2 ne sont pas disponibles dans les éléments consultés.

Les 190 tests et la couverture locale proviennent de `mvn -B clean verify` et de `target/site/jacoco/jacoco.xml`. Les branches atteignent 83,9 % et les lignes 90,2 %. Le [relevé T0](SPRINT2_T0.md), la [CI de dev](https://github.com/vector6376/BUT3_QUAL_DEV_GROUPE_5/actions/runs/52179916855) et les [contrôles de la PR 15](https://github.com/vector6376/BUT3_QUAL_DEV_GROUPE_5/pull/15/checks) donnent les références utilisées.

## Qualité et améliorations

Les tests ajoutés couvrent la grille 3D, les en-têtes, les déplacements de l’aspirateur et le lancement d’un fichier. Un périmètre avec une altitude minimale négative produit une erreur de format explicite.

`LecteurFichier`, `RobotManager` et `DeplacementRapide` ont désormais respectivement 96,8 %, 100 % et 100 % de lignes couvertes. `DeplacementAspirateur` atteint 86,7 %. Les anciens points d’entrée de démonstration `ReadFile` et `DemarreTondeuse` restent à 0 % sur les lignes. Le nouveau lanceur est testé pour le drone, le mode rapide et un fichier absent. Les anciens points d’entrée pourront être testés davantage si leur comportement évolue.

Le contrôle de la PR 15 indique 0 nouvelle anomalie et une Quality Gate passée. Les mesures globales et les éventuelles anomalies restantes demandent encore une validation sur la version intégrée. Les éléments non mesurés sont laissés ouverts. Les [notes de revue](docs/revues-sprint2.md) portent sur les PR 14 et 15 après leur fusion.

## Actions restantes

- Faire relire et intégrer les derniers changements de `dev` et de cette branche dans `main` selon le processus de l’équipe.
- Valider les critères de fin des US et reporter la vélocité et le RAF définitifs dans Trello et ce bilan.
- Compléter les mesures globales Sonar et justifier les éventuels écarts avec des données du même périmètre.
- Confirmer avec l’équipe les éléments restants de US22 et conserver les preuves des revues réellement effectuées.
