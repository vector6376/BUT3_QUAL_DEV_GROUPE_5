# Architecture du pilotage par fichier (Sprint 2)

Ce document couvre la tâche T1 du Sprint 2 (US14) : l'analyse du fichier de paramétrage et l'architecture qui sépare lecture, interprétation et exécution. Les diagrammes UML et la justification détaillée des patterns relèvent de la tâche T2.

## 1. Analyse de `src/main/resources/tondeuse.txt`

### Contenu

Le fichier tient sur une seule ligne :

```text
5 5 1 2 N GAGAGAGAA 3 3 E AADAADADDA
```

### Interprétation

| Élément | Valeur | Sens |
|---|---|---|
| En-tête | `5 5` | Coin supérieur droit de la pelouse. Les coordonnées vont de 0 à 5 sur l'axe vertical et horizontal, comme `new Tondeuse(5, 5, ...)` qui crée une `Grille2D` de 6 × 6 cases. |
| Robot 1, position | `1 2 N` | Tondeuse en (1, 2), c'est sa position de départ, et elle est orientée au nord. |
| Robot 1, instructions | `GAGAGAGAA` | Suite de commandes `A` (avancer), `G` (pivoter à gauche), `D` (pivoter à droite). |
| Robot 2, position | `3 3 E` | Tondeuse en (3, 3), orientée à l'est. |
| Robot 2, instructions | `AADAADADDA` | Même alphabet de commandes. |

Les robots sont décrits l'un après l'autre et partagent la même pelouse. Ce sont exactement les deux scénarios de `TestTondeuse` (`testDeplacementTondeuse` et `testUnAutreDeplacementTondeuse`). Ainsi, les positions finales des deux tondeuses sont (1, 1, N) et (5, 5, E).

### Limites constatées

1. **Pas de type de robot.** Le format est fait pour les tondeuses, il ne permet pas de décrire un drone (position en 3D) ni un aspirateur (obstacles).
2. **Tout est sur une seule ligne.** Rien ne sépare un robot du suivant, on ne repère la fin des instructions de la tondeuse que parce que le terme suivant est un nombre. Le format est fragile, et en cas d'erreur, on ne peut pas indiquer à quelle ligne elle se trouve.
3. **La lecture actuelle casse un fichier sur plusieurs lignes.** `dao.FileReader` concatène les lignes sans séparateur : un fichier `5 5` / `1 2 N` deviendrait `5 51 2 N`.
4. **Code de lecture à revoir** (pour US15, tâches de Nino) : chemin écrit en dur, nom en collision avec `java.io.FileReader`, `Scanner` non fermé si une exception survient, aucun traitement du fichier vide.
5. **Convention d'axe à documenter.** Dans ce projet, `N` décrémente `y` (`StrategieTondeuse`), alors que dans l'énoncé de la tondeuse `N` incrémente `y` (le premier scénario donne `1 3 N`). Les tests existants reposent sur ce sens de déplacement dans le projet : on le conserve pour éviter toute régression, mais il doit être écrit dans la documentation.

## 2. Format de fichier proposé

Principes :

- **une information par ligne** (pour des messages d'erreur avec numéro de ligne).
- **un bloc par robot**, qui commence par une ligne d'en-tête contenant son type et ses paramètres.
- les lignes vides et les lignes commençant par `#` sont ignorées.
- **les anciens fichiers fonctionnent toujours** : un fichier qui commence par un nombre est lu dans l'ancien format, donc `tondeuse.txt` reste valide sans modification.

```text
# Tondeuse : coin supérieur droit, puis mode facultatif (STANDARD par défaut)
TONDEUSE 5 5
1 2 N
GAGAGAGAA

TONDEUSE 5 5 RAPIDE
3 3 E
AADAADADDA

# Drone : périmètre minX maxX minY maxY minZ maxZ
DRONE 0 5 0 5 0 3
1 1 0 N
DECOLLER
MONTER 2
ALLER 3 3 2
STATIONNAIRE
TOURNER
RETOUR
```

| Type | En-tête | Position initiale | Instructions |
|---|---|---|---|
| `TONDEUSE` | `TONDEUSE maxX maxY [STANDARD\|RAPIDE]` | `x y O` | une ligne de lettres `A`, `G`, `D` |
| `DRONE` | `DRONE minX maxX minY maxY minZ maxZ` | `x y z O` | une instruction par ligne : `DECOLLER`, `ATTERRIR`, `MONTER n`, `DESCENDRE n`, `TOURNER`, `STATIONNAIRE`, `HORIZONTAL dx dy`, `DIAGONAL dx dy dz`, `ALLER x y z`, `RETOUR` |
| `ASPIRATEUR` | `ASPIRATEUR maxX maxY` | `x y O` | des lignes `OBSTACLE x y`, puis une ligne de lettres `A`, `G`, `D` (`A` avance jusqu'au prochain obstacle ou au bord) |

## 3. Architecture : lecture, interprétation, exécution

Le traitement d'un fichier suit une chaîne de quatre étapes. Chacune a une seule responsabilité, et ne dépend que du résultat de l'étape précédente.

```mermaid
flowchart TD
    F[fichier] --> L["1. LECTURE<br/>LecteurFichier"]
    L -- lignes de texte --> I["2. INTERPRÉTATION<br/>parseurs"]
    I -- "programmes : type, paramètres, instructions" --> C["3. CRÉATION<br/>RobotFactory"]
    C -- robots --> E["4. EXÉCUTION<br/>ExecuteurInstructions + Instruction"]
    E --> S["stratégies du Sprint 1 (modèle)"]
```

### Responsabilités

| Étape | Classe(s) prévue(s) | Responsabilité | Ne fait pas | Responsable |
|---|---|---|---|---|
| 1. Lecture | `dao.LecteurFichier` (remplace `dao.FileReader`) | Ouvrir le fichier et renvoyer ses lignes. Erreur explicite si le fichier est absent, inaccessible ou vide. | Ne comprend pas le contenu. | Nino (T24, T25) |
| 2. Interprétation | `ParseurEnTete`, `ParseurInstructions`, `InterpreteurFichier` | Transformer les lignes en *programmes* : type de robot, paramètres et liste d'objets `Instruction`. Erreur explicite (avec numéro de ligne) en cas de structure incorrecte, paramètre manquant ou invalide, type ou instruction inconnus. | Ne crée pas de robot, n'exécute rien. | Nino (T26 à T28) |
| 3. Création | `RobotFactory` | Instancier le bon robot à partir du type et des paramètres. Refuser un type inconnu. | Ne lit pas le fichier, n'exécute rien. | Lilian (T9, T10) |
| 4. Exécution | `commande.Instruction` (pattern Command), `ExecuteurInstructions` | Exécuter les instructions dans l'ordre sur le robot, vérifier leur compatibilité avec ce robot, et signaler la première instruction refusée (numéro, libellé, cause). | Ne contient aucune logique de mouvement : elle délègue au modèle. | Anass (T3 à T5) |
| Modèle | `Tondeuse`, `Drone`, stratégies du Sprint 1 | Faire les mouvements et faire respecter les limites (bord de la grille, périmètre, état en vol). | Inchangé par le Sprint 2. | Déjà livré |
| Point d'entrée | `start` (classe `main`) | Enchaîner les quatre étapes et afficher le résultat ou l'erreur. | Ne contient aucune logique métier. | Nino (T24, en reprenant `start/ReadFile.java`) |

### Contrats entre les étapes

- **Lecture → interprétation** : une `List<String>` de lignes. L'interpréteur ne connaît pas l'origine des lignes, ce qui permet de le tester sans fichier.
- **Interprétation → création et exécution** : un *programme* par robot, qui regroupe le type, les paramètres et la `List<Instruction<...>>`. Les instructions sont créées sans robot ; elles ne le reçoivent qu'à l'exécution.
- **Exécution → modèle** : chaque `Instruction` appelle une opération publique déjà existante.
  - Une commande `A`/`G`/`D` appelle `robot.getStrategieDeplacement().deplacer(robot, commande)`, comme le fait déjà `RobotManager`.
  - Une instruction de drone appelle `Drone` (qui délègue à `StrategieDeplacementDrone`) ou `PilotageDroneService` pour `ALLER` et `RETOUR`.

### Faible couplage

- Les dépendances vont dans un seul sens : `start` → interprétation et création → exécution → modèle.
- L'exécuteur dépend uniquement de l'interface `Instruction`, et non des classes d'instructions ou de robots.
- Chaque étape se teste seule : l'interprétation avec des listes de chaînes, l'exécution avec des instructions construites à la main.

### Réutilisation et zéro duplication

- Les déplacements restent dans les stratégies du Sprint 1 (`StrategieTondeuse`, `DeplacementRapide`, `StrategieDeplacementDrone`).
- Le pilotage par coordonnées et le retour au point de départ réutilisent `PilotageDroneService`.
- Les erreurs de déplacement réutilisent `DeplacementException` et `DeplacementInvalideException`.

### Gestion des erreurs : quelle étape traite quel cas

| Cas d'erreur | Étape qui le détecte |
|---|---|
| Fichier absent ou inaccessible | 1. Lecture |
| Fichier vide | 1. Lecture |
| Structure de fichier incorrecte | 2. Interprétation |
| Paramètres manquants ou invalides | 2. Interprétation |
| Type de robot inconnu | 2. Interprétation (mot-clé d'en-tête), puis 3. Création |
| Instruction inconnue | 2. Interprétation |
| Instruction incompatible avec le type de robot (ex. `DECOLLER` pour une tondeuse) | 2. Interprétation : le parseur connaît le type du bloc et refuse l'instruction ; 4. Exécution le vérifie encore |
| Coordonnées invalides (position de départ hors zone) | 3. Création : le robot refuse une position hors grille ou hors périmètre |
| Déplacement en dehors du périmètre | 4. Exécution : la stratégie du robot lève une exception |
| Erreur pendant l'exécution | 4. Exécution : arrêt du robot concerné, message avec le numéro et le libellé de l'instruction, puis passage au robot suivant |

Chaque message indique l'origine de l'erreur : le numéro de ligne pour la lecture et l'interprétation, le numéro d'instruction pour l'exécution.

### Ajouter un robot ou une instruction

- **Une instruction** : une nouvelle classe qui implémente `Instruction`, et son mot-clé dans le parseur. L'exécuteur ne change pas.
- **Un type de robot** : son modèle et sa stratégie, une entrée dans `RobotFactory` et son mot-clé d'en-tête. Le reste de la chaîne ne change pas.

Le détail et la justification des patterns sont dans [conception.md](conception.md).
