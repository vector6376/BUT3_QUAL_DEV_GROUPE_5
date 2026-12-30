# Revues du Sprint 2

## PR 14, erreurs d’exécution

La [PR 14](https://github.com/vector6376/BUT3_QUAL_DEV_GROUPE_5/pull/14) ajoute la vérification du type de robot et le numéro de l’instruction dans les erreurs. Les tests couvrent les instructions incompatibles, les erreurs pendant une mission et la position du robot après un refus.

Un point à garder en tête pour la suite, `accepte` accepte par défaut tous les robots non nuls. Si on ajoute une instruction réservée à un type de robot, il faut redéfinir cette méthode. Les instructions actuelles le font déjà.

## PR 15, tests de non-régression

La [PR 15](https://github.com/vector6376/BUT3_QUAL_DEV_GROUPE_5/pull/15) ajoute des tests sur les bords de grille, les obstacles, les limites du drone et les missions qui s’arrêtent en cours de route. Les tests vérifient les positions et les erreurs attendues. Les tests des stratégies restent séparés de ceux de l’exécuteur.

La CI de la PR est passée. Aucun problème bloquant n’a été relevé dans les scénarios relus.

Les deux PR étaient déjà fusionnées au moment de cette relecture. Pour les prochaines, on fera la relecture avant la fusion.
