# Revues du Sprint 2

Ces notes proviennent d’une revue technique assistée après la fusion des PR 14 et 15. Elles ne constituent pas une approbation GitHub de Mattéo. Une revue avant fusion reste nécessaire pour les prochaines PR.

## PR 14, erreurs d’exécution

[PR 14](https://github.com/vector6376/BUT3_QUAL_DEV_GROUPE_5/pull/14) introduit le contrôle de compatibilité et le numéro d’instruction dans les erreurs. Les instructions pour robots au sol et drones conservent leurs contrôles de type. Les tests couvrent les instructions incompatibles, les erreurs en cours de mission et la conservation de la position après un refus.

La méthode `accepte` par défaut accepte tout robot non nul. Une nouvelle instruction réservée à un type de robot doit donc redéfinir cette méthode. Les instructions existantes le font. Cette convention mérite d’être rappelée lors de l’ajout d’un type d’instruction.

## PR 15, non-régression

[PR 15](https://github.com/vector6376/BUT3_QUAL_DEV_GROUPE_5/pull/15) ajoute des scénarios pour les bords de grille, les obstacles, les limites du drone et les missions interrompues. Les assertions vérifient les positions et les erreurs attendues. Les tests de stratégie restent séparés de l’exécuteur.

Les contrôles CI de cette PR ont réussi. Aucun point bloquant n’a été relevé dans les scénarios examinés.
