# Historique du Sprint 1

Ce document conserve les mesures et la présentation de la stratégie à la fin du Sprint 1. Les instructions actuelles sont dans le [README](../README.md).

## Tondeuse — Design Pattern Strategy

## Modifications

- `IRobot` expose `getStrategieDeplacement()`.
- `RobotManager` est le **contexte** : il délègue la commande à la stratégie de son robot.
- `StrategieDeplacement` est l'interface du pattern.
- `StrategieTondeuse` conserve `A` = avancer d'une case, `G` et `D` = tourner de 90°.
- `DeplacementRapide` donne `A` = avancer de deux cases. Les rotations sont inchangées.
- `Tondeuse` porte le **paramètre** `EModeDeplacement` (`STANDARD` ou `RAPIDE`). Le constructeur historique conserve STANDARD par défaut. `setModeDeplacement(...)` permet un changement pendant l'exécution.
- `Aspirateur` possède une stratégie dédiée : la commande `A` le fait avancer jusqu'à la case précédant un obstacle ou le bord de la grille. Les rotations restent de 90°.
- `Drone` délègue ses déplacements à `StrategieDeplacementDrone`; un déplacement horizontal conserve Z et un déplacement diagonal change X, Y et Z.
- `Perimetre` refuse les altitudes minimales négatives et le vol stationnaire est réservé à un drone en vol.
- `Grille.ajouterObstacle(x, y)` marque une case comme obstacle ; `estObstacle(x, y)` permet de le vérifier.
- `Grille.getCase` vérifie explicitement les limites de la grille, y compris les coordonnées négatives.

## Architecture

```text
RobotManager ----> IRobot <---- Tondeuse
                       |               +-- stratégie existante
                       |
                       +---------- Aspirateur
                                       +-- DeplacementAspirateur
```

Le gestionnaire délègue au contrat commun `IRobot`. L'aspirateur a sa stratégie dédiée ; le comportement de la tondeuse reste inchangé.

Le gestionnaire ignore la logique de mouvement : il délègue à l'objet `StrategieDeplacement` fourni par le robot.

Le pilotage du drone délègue les déplacements X/Y à `StrategieDeplacementDrone` et utilise les opérations d'altitude du drone pour monter ou descendre.

## Exécuter

- Projet Maven Java 8+.
- `mvn test` : exécute `TestTondeuse`, `TestAspirateur` et `TestGrille` avec JUnit 4.13.2.
- `mvn verify` : exécute les tests et génère le rapport de couverture JaCoCo dans `target/site/jacoco/index.html`.
- `mvn exec:java -Dexec.mainClass=start.DemarreTondeuse` (si le plugin exec Maven est disponible), ou exécuter `DemarreTondeuse.main()` depuis IntelliJ.

## Mesures de départ (T1)

Relevé fait le 24/11/2026 sur la branche `Anass` après fusion de `main`, avec `mvn clean verify` (JUnit 4.13.2, JaCoCo 0.8.12). Le rapport est dans `target/site/jacoco/index.html`.

**Tests : 15, tous verts**

| Classe de test | Tests |
|---|---|
| `TestTondeuse` | 11 |
| `TestAspirateur` | 3 |
| `TestGrille` | 1 |

**Couverture globale**

| Instructions | Branches | Lignes | Méthodes |
|---|---|---|---|
| 64,0 % (639/998) | 58,4 % (45/77) | 67,3 % (150/223) | 69,7 % (46/66) |

**Classes les moins couvertes** (lignes)

| Classe | Lignes | Remarque |
|---|---|---|
| `Grille3D` | 0 % (0/18) | aucun test |
| `FileReader`, `ReadFile`, `DemarreTondeuse` | 0 % | lecture de fichier et `main` de démo |
| `Aspirateur` | 76,2 % | validations `null` non testées |
| `DeplacementAspirateur` | 81,5 % | branches d'erreur non testées |
| `Tondeuse` | 83,8 % | |
| `StrategieTondeuse` | 86,8 % | |

## Scénarios couverts

- Deux scénarios historiques préservés.
- Même commande A : une case en STANDARD, deux en RAPIDE.
- Changement de stratégie pendant l'exécution sans remplacer le manager.
- Rotations identiques, quel que soit le mode.
- Sortie de grille : exception et position conservée, y compris côté négatif.
- Validation d'un mode `null`.

## Bilan comparatif avant/après (T21)

Comparaison du relevé T1 du 24/11/2026 et de la mesure finale du 30/11/2026, réalisée avec `mvn clean verify`.

| Mesure | Avant | Après | Évolution |
|---|---:|---:|---:|
| Tests réussis | 15/15 | 58/58 | +43 tests |
| Instructions couvertes | 64,0 % (639/998) | 74,4 % (1 376/1 850) | +10,4 points |
| Branches couvertes | 58,4 % (45/77) | 72,8 % (147/202) | +14,4 points |
| Lignes couvertes | 67,3 % (150/223) | 76,6 % (320/418) | +9,3 points |

Le rapport JaCoCo complet est généré dans `target/site/jacoco/index.html` et téléversé comme artefact par le workflow GitHub Actions.
