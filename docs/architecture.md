# Architecture du pilotage par fichier (Sprint 2)

Ce document couvre la tâche T1 du Sprint 2 (US14) : l'analyse du fichier de paramétrage et l'architecture qui sépare lecture, interprétation et exécution. Les diagrammes UML et la justification détaillée des patterns relèvent de la tâche T2.

## 1. Analyse de `src/main/resources/tondeuse.txt`

### Contenu

Le fichier tient sur une seule ligne, sans retour à la ligne final :

```text
5 5 1 2 N GAGAGAGAA 3 3 E AADAADADDA
```

### Interprétation

| Élément | Valeur | Sens |
|---|---|---|
| En-tête | `5 5` | Coin supérieur droit de la pelouse. Les coordonnées vont de 0 à 5 sur chaque axe, comme `new Tondeuse(5, 5, ...)` qui crée une `Grille2D` de 6 × 6 cases. |
| Robot 1, position | `1 2 N` | Tondeuse en (1, 2), orientée au nord. |
| Robot 1, instructions | `GAGAGAGAA` | Suite de commandes `A` (avancer), `G` (pivoter à gauche), `D` (pivoter à droite). |
| Robot 2, position | `3 3 E` | Tondeuse en (3, 3), orientée à l'est. |
| Robot 2, instructions | `AADAADADDA` | Même alphabet de commandes. |

Les robots sont décrits l'un après l'autre et partagent la même pelouse. Ce sont exactement les deux scénarios historiques de `TestTondeuse` (`testDeplacementTondeuse` et `testUnAutreDeplacementTondeuse`). Avec la convention du projet, ils donnent (1, 1, N) et (5, 5, E).

### Limites constatées

1. **Pas de type de robot.** Le format suppose que tous les robots sont des tondeuses. Il ne permet pas de décrire un drone (position en 3D, périmètre, instructions propres) ni un aspirateur (obstacles).
2. **Pas de séparateur structurel.** Tout est sur une ligne : on ne repère la fin des instructions d'un robot que parce que le jeton suivant est un nombre. Le format est fragile, et une erreur de syntaxe ne peut pas être localisée par numéro de ligne.
3. **La lecture actuelle casse un fichier sur plusieurs lignes.** `dao.FileReader` concatène les lignes sans séparateur : un fichier `5 5` / `1 2 N` deviendrait `5 51 2 N`.
4. **Code de lecture à revoir** (pour US15, tâches de Nino) : chemin écrit en dur, nom en collision avec `java.io.FileReader`, `Scanner` non fermé si une exception survient (pas de `try-with-resources`), aucun traitement du fichier vide.
5. **Convention d'axe à documenter.** Dans ce projet, `N` décrémente `y` (`StrategieTondeuse`), alors que dans l'énoncé classique de la tondeuse `N` incrémente `y` (le premier scénario y donne `1 3 N`). Les tests existants reposent sur la convention du projet : on la conserve pour éviter toute régression, mais elle doit être écrite dans la documentation.

## 2. Format de fichier proposé

*Proposition à valider avec Nino (parseur, T26/T27) et Lilian (types de robots, T9/T10).*

Principes :

- **une information par ligne** (pour des messages d'erreur avec numéro de ligne) ;
- **un bloc par robot**, qui commence par une ligne d'en-tête contenant son type et ses paramètres ;
- les lignes vides et les lignes commençant par `#` sont ignorées ;
- **compatibilité ascendante** : un fichier dont le premier jeton est un nombre est lu dans l'ancien format, donc `tondeuse.txt` reste valide sans modification.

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
| `ASPIRATEUR` | à trancher par Lilian (T9) : garder le robot (en ajoutant des lignes `OBSTACLE x y`) ou le retirer du pilotage par fichier | | |

Chaque instruction du drone correspond à une opération déjà écrite au Sprint 1 (`Drone`, `StrategieDeplacementDrone`, `PilotageDroneService`) : le format n'introduit aucun nouveau mouvement.

## 3. Architecture : lecture, interprétation, exécution

Le traitement d'un fichier suit une chaîne de quatre étapes. Chacune a une seule responsabilité, et ne dépend que du résultat de l'étape précédente.

```text
 fichier ──► 1. LECTURE ──► lignes ──► 2. INTERPRÉTATION ──► programmes ──► 3. CRÉATION ──► robots ──► 4. EXÉCUTION
              (dao)                     (parseur)            (type,          (RobotFactory)               (ExecuteurInstructions
                                                               paramètres,                                  + Instruction)
                                                               instructions)                                    │
                                                                                                                ▼
                                                                                         stratégies du Sprint 1 (modèle)
```

### Responsabilités

| Étape | Classe(s) prévue(s) | Responsabilité | Ne fait pas | Responsable |
|---|---|---|---|---|
| 1. Lecture | `dao.LecteurFichier` (remplace `dao.FileReader`) | Ouvrir le fichier et renvoyer ses lignes. Erreur explicite si le fichier est absent, inaccessible ou vide. | Ne comprend pas le contenu. | Nino (T24, T25) |
| 2. Interprétation | `ParseurEnTete`, `ParseurInstructions`, `InterpreteurFichier` | Transformer les lignes en *programmes* : type de robot, paramètres et liste d'objets `Instruction`. Erreur explicite (avec numéro de ligne) en cas de structure incorrecte, paramètre manquant ou invalide, type ou instruction inconnus. | Ne crée pas de robot, n'exécute rien. | Nino (T26 à T28) |
| 3. Création | `RobotFactory` | Instancier le bon robot à partir du type et des paramètres. Refuser un type inconnu. | Ne lit pas le fichier, n'exécute rien. | Lilian (T9, T10) |
| 4. Exécution | `commande.Instruction` (pattern Command), `ExecuteurInstructions` | Exécuter les instructions dans l'ordre sur le robot, vérifier leur compatibilité avec ce robot, et signaler la première instruction refusée (numéro, libellé, cause). | Ne contient aucune logique de mouvement : elle délègue au modèle. | Anass (T3 à T5) |
| Modèle | `Tondeuse`, `Drone`, stratégies du Sprint 1 | Faire les mouvements et faire respecter les limites (bord de la grille, périmètre, état en vol). | Inchangé par le Sprint 2. | Déjà livré |
| Point d'entrée | `start` (classe `main`) | Enchaîner les quatre étapes et afficher le résultat ou l'erreur. | | À répartir |

### Contrats entre les étapes

- **Lecture → interprétation** : une `List<String>` de lignes. L'interpréteur ne connaît pas l'origine des lignes, ce qui permet de le tester sans fichier.
- **Interprétation → création et exécution** : un *programme* par robot, qui regroupe le type, les paramètres et la `List<Instruction<...>>`. Les instructions sont créées sans robot ; elles ne le reçoivent qu'à l'exécution.
- **Exécution → modèle** : chaque `Instruction` appelle une opération publique déjà existante.
  - Une commande `A`/`G`/`D` appelle `robot.getStrategieDeplacement().deplacer(robot, commande)`, comme le fait déjà `RobotManager`.
  - Une instruction de drone appelle `Drone` (qui délègue à `StrategieDeplacementDrone`) ou `PilotageDroneService` pour `ALLER` et `RETOUR`.

### Faible couplage

- Les dépendances vont dans un seul sens : `start` → interprétation et création → exécution → modèle. Le modèle ne connaît ni le fichier ni le parseur.
- L'exécuteur dépend uniquement de l'interface `Instruction`, et pas des classes concrètes de robots ou d'instructions.
- Chaque étape se teste seule : l'interprétation avec des listes de chaînes, l'exécution avec des instructions construites à la main.

### Réutilisation et zéro duplication

- Les déplacements restent dans les stratégies du Sprint 1 (`StrategieTondeuse`, `DeplacementRapide`, `StrategieDeplacementDrone`) : une instruction ne recalcule jamais une position.
- Le pilotage par coordonnées et le retour au point de départ réutilisent `PilotageDroneService` tel quel.
- Les erreurs de déplacement réutilisent `DeplacementException` et `DeplacementInvalideException`, étendues si besoin par Lilian (T12).

### Extensibilité

- **Ajouter une instruction** : écrire une classe qui implémente `Instruction` et l'associer à son mot-clé dans le parseur d'instructions. L'exécuteur et les robots ne changent pas.
- **Ajouter un type de robot** : écrire le modèle et sa stratégie de déplacement, ajouter une entrée dans `RobotFactory` et le mot-clé d'en-tête dans le parseur. Le reste de la chaîne ne change pas.

## 4. Points à trancher avec l'équipe

1. Valider le format de fichier de la section 2, notamment les mots-clés du drone (Nino, Lilian).
2. Décider du sort de `Aspirateur` et `DeplacementAspirateur` dans le pilotage par fichier (Lilian, T9).
3. Comportement en cas d'erreur pendant l'exécution : arrêter seulement le robot fautif et continuer avec les suivants, ou arrêter tout le fichier. Proposition : arrêter le robot fautif, signaler l'erreur, puis passer au robot suivant.
4. Écrire la convention d'axe (`N` = `y - 1`) dans le README (Lilian, T14).
