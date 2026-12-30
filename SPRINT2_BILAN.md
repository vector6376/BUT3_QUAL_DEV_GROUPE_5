# Bilan du Sprint 2

## Mesure locale

Le bilan part de `dev` au commit `89cb16a`. La mesure inclut les modifications de cette branche de travail. La commande `mvn -B clean verify` termine avec succès et produit le rapport `target/site/jacoco/index.html`.

Les 184 tests passent. Les valeurs JaCoCo sont lues dans `target/site/jacoco/jacoco.xml`.

## Tableau de 14 indicateurs

La liste officielle des 14 indicateurs n’apparaît pas dans les documents du dépôt. Le tableau propose une sélection à partir des mesures disponibles. Les indicateurs Sonar du T0 portent sur l’ensemble de `main`. Les dernières mesures accessibles dans le contrôle de la PR 15 portent sur le code nouveau de cette PR. Ces périmètres ne permettent pas de calculer une évolution directe.

| Indicateur | T0 | Dernière mesure disponible |
|---|---:|---|
| 1. Tests exécutés | 58 | 184 en local |
| 2. Tests réussis | 58 | 184 en local |
| 3. Échecs et erreurs | 0 et 0 | 0 et 0 en local |
| 4. JaCoCo, instructions | 74,4 % (1 376/1 850) | 87,2 % (3 773/4 328) |
| 5. JaCoCo, branches | 72,8 % (147/202) | 83,9 % (319/380) |
| 6. JaCoCo, lignes | 76,8 % (324/422) | 89,7 % (764/852) |
| 7. CI | Succès sur `main` | Succès sur `dev` avant les modifications locales |
| 8. Sonar, couverture | 75,5 % globale | 100,0 % sur le code nouveau de la PR 15 |
| 9. Sonar, duplication | 0,0 % globale | 0,0 % sur le code nouveau de la PR 15 |
| 10. Sonar, dette technique | 0 | Valeur globale non relevée |
| 11. Sonar, fiabilité | A, 0 problème ouvert | Note globale non relevée |
| 12. Sonar, maintenabilité | A, 0 problème ouvert | Note globale non relevée |
| 13. Sonar, nouvelles anomalies | Période non relevée | 0 sur la PR 15 |
| 14. Quality Gate | Passed sur `main` | Passed sur la PR 15 |

Sources du T0 et de la mesure locale dans [SPRINT2_T0.md](SPRINT2_T0.md) et le rapport JaCoCo. La [CI de `dev`](https://github.com/vector6376/BUT3_QUAL_DEV_GROUPE_5/actions/runs/52179916855) et les [contrôles de la PR 15](https://github.com/vector6376/BUT3_QUAL_DEV_GROUPE_5/pull/15/checks) concernent le code avant les modifications locales. Une nouvelle PR permettra de relever les contrôles de cette branche.

Les instructions couvertes progressent de 12,8 points depuis le T0. Les lignes progressent de 12,9 points. La couverture des méthodes atteint 91,0 % (192/211).

## Qualité et tests

Les tests ajoutés couvrent les couches de la grille 3D, leurs obstacles et les limites des coordonnées. Ils vérifient aussi des en-têtes de fichiers et les déplacements de l’aspirateur vers le nord et l’ouest. Un périmètre de drone dont l’altitude minimale est négative produit maintenant une `FormatFichierException` avec le numéro de ligne.

Les deux classes de démarrage restent sans couverture de lignes. Elles servent de points d’entrée de démonstration. La couverture ne prouve pas à elle seule que tous les comportements sont validés.

## Bilan Agile

Les contributions d’architecture, de lecture et d’interprétation des fichiers, d’exécution et de tests sont intégrées dans `dev`. Les PR 14 et 15 ont été fusionnées dans `dev`. Les mesures locales incluent ensuite les modifications de la présente branche.

La vélocité prévisionnelle et les points des User Stories du Sprint 2 ne figurent pas dans les documents du dépôt. La vélocité réelle et le reste à faire en points nécessitent les estimations du tableau Trello et la validation des User Stories par l’équipe. Aucun total de points n’est supposé ici.

Le statut de T19 reste à confirmer par l’équipe. La revue de cette branche, les contrôles de sa PR et les mesures globales Sonar restent à relever avant de déclarer le bilan définitivement validé.
