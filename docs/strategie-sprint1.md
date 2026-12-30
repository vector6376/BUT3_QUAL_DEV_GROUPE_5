# Historique du Sprint 1

## Stratégie de déplacement

`RobotManager` reçoit la commande et la transmet à la stratégie du robot via `IRobot`. L’interface `StrategieDeplacement` permet de changer de stratégie sans modifier le gestionnaire.

- `StrategieTondeuse` avance d’une case avec `A` et tourne avec `G` ou `D`.
- `DeplacementRapide` avance de deux cases. Les rotations restent les mêmes.
- `Tondeuse` utilise le mode `STANDARD` par défaut. On peut passer en mode `RAPIDE` avec `setModeDeplacement(...)`.
- `DeplacementAspirateur` fait avancer l’aspirateur jusqu’à un obstacle ou au bord de la grille.
- `StrategieDeplacementDrone` gère les déplacements du drone. Un déplacement horizontal garde l’altitude et un déplacement diagonal change X, Y et Z.
- `Perimetre` refuse les altitudes minimales négatives. Le vol stationnaire demande un drone en vol.
- `Grille` permet d’ajouter des obstacles et de vérifier les coordonnées d’une case.

## Mesures de départ

On a lancé `mvn clean verify` le 24/11/2026 sur la branche de travail après fusion de `main`. Le rapport JaCoCo était dans `target/site/jacoco/index.html`.

Les 15 tests passaient avec JUnit 4.13.2 et JaCoCo 0.8.12.

| Classe de test | Tests |
|---|---:|
| `TestTondeuse` | 11 |
| `TestAspirateur` | 3 |
| `TestGrille` | 1 |

| Instructions | Branches | Lignes | Méthodes |
|---|---|---|---|
| 64,0 % (639/998) | 58,4 % (45/77) | 67,3 % (150/223) | 69,7 % (46/66) |

| Classe | Lignes | À tester à ce moment-là |
|---|---|---|
| `Grille3D` | 0 % (0/18) | Aucun test |
| `FileReader`, `ReadFile`, `DemarreTondeuse` | 0 % | Lecture et démarrage |
| `Aspirateur` | 76,2 % | Valeurs `null` |
| `DeplacementAspirateur` | 81,5 % | Cas d’erreur |
| `Tondeuse` | 83,8 % | |
| `StrategieTondeuse` | 86,8 % | |

## Scénarios testés

- Les deux anciens scénarios de tondeuse passent toujours.
- Avec `A`, le mode `STANDARD` avance d’une case et le mode `RAPIDE` de deux.
- On peut changer de stratégie pendant l’exécution.
- Les rotations restent les mêmes dans les deux modes.
- Une sortie de grille est refusée et la position reste inchangée.
- Un mode `null` est refusé.

## Comparaison en fin de Sprint 1

On a fait le deuxième relevé le 30/11/2026 avec `mvn clean verify`.

| Mesure | Avant | Après | Évolution |
|---|---:|---:|---:|
| Tests réussis | 15/15 | 58/58 | +43 tests |
| Instructions couvertes | 64,0 % (639/998) | 74,4 % (1 376/1 850) | +10,4 points |
| Branches couvertes | 58,4 % (45/77) | 72,8 % (147/202) | +14,4 points |
| Lignes couvertes | 67,3 % (150/223) | 76,6 % (320/418) | +9,3 points |

Le rapport JaCoCo est aussi disponible dans les fichiers du workflow GitHub Actions. Pour compiler et lancer la version actuelle, les commandes sont dans le [README](../README.md).
