# Conception : diagrammes UML et justification des choix (Sprint 2)

Ce document couvre la tâche T2 du Sprint 2 (US14). Il complète [architecture.md](architecture.md), qui analyse le fichier de paramétrage et décrit les quatre étapes du traitement : lecture, interprétation, création, exécution.

Les diagrammes sont écrits en [Mermaid](https://mermaid.js.org/) : GitHub les affiche directement, et ils restent modifiables comme du texte, dans le même commit que le code.

Les mêmes diagrammes existent en images, pour les voir en grand ou les insérer dans un rapport : [uml/diagramme-classes.png](uml/diagramme-classes.png) et [uml/diagramme-sequence.png](uml/diagramme-sequence.png). Ces images sont générées à partir des blocs Mermaid ci-dessous : si un diagramme change, il faut les régénérer.

Légende : les classes marquées « Sprint 2 » sont à créer pendant ce sprint ; les autres existent déjà depuis le Sprint 1.

## 1. Diagramme de classes général

Le diagramme montre tout le système. Les classes sont regroupées par étape de la chaîne (lecture, interprétation, création, exécution), puis par famille de robots. Seules les méthodes utiles à la compréhension sont affichées.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB

    class Application {
        <<Sprint 2>>
        +main(args)$
    }

    namespace Lecture {
        class LecteurFichier {
            <<Sprint 2>>
            +lireLignes(chemin) List~String~
        }
    }

    namespace Interpretation {
        class InterpreteurFichier {
            <<Sprint 2>>
            +interpreter(lignes) List~ProgrammeRobot~
        }
        class ParseurEnTete {
            <<Sprint 2>>
        }
        class ParseurInstructions {
            <<Sprint 2>>
        }
        class ProgrammeRobot {
            <<Sprint 2>>
            +type
            +parametres
            +instructions
        }
    }

    namespace Creation {
        class RobotFactory {
            <<Sprint 2>>
            +creer(programme) robot
        }
    }

    namespace Execution {
        class ExecuteurInstructions~R~ {
            <<Sprint 2>>
            +executer(instructions)
        }
        class Instruction~R~ {
            <<interface>>
            +executer(R robot)
        }
        class InstructionDeplacementSol {
            <<Sprint 2>>
            -commande : A, G ou D
        }
        class InstructionDrone {
            <<Sprint 2>>
            +decoller()$
            +monter(n)$
            +allerA(x, y, z)$
        }
    }

    namespace RobotsAuSol {
        class IRobot {
            <<interface>>
            +getStrategieDeplacement()
        }
        class Tondeuse {
            +setModeDeplacement(mode)
        }
        class Aspirateur
        class StrategieDeplacement {
            <<interface>>
            +deplacer(robot, commande)
        }
        class StrategieTondeuse
        class DeplacementRapide
        class DeplacementAspirateur
    }

    namespace RobotVolant {
        class Drone {
            +decoller()
            +atterrir()
            +monter(n)
            +descendre(n)
            +tourner()
            +volStationnaire()
        }
        class StrategieDeplacementDrone {
            +deplacerHorizontalement(drone, dx, dy)
            +deplacerDiagonalement(drone, dx, dy, dz)
        }
        class Perimetre {
            +contient(position) boolean
        }
        class PilotageDroneService {
            +allerA(x, y, z)
            +retourPointDeDepart()
        }
    }

    Application ..> LecteurFichier : 1. lire
    Application ..> InterpreteurFichier : 2. interpréter
    Application ..> RobotFactory : 3. créer
    Application ..> ExecuteurInstructions : 4. exécuter

    InterpreteurFichier --> ParseurEnTete
    InterpreteurFichier --> ParseurInstructions
    InterpreteurFichier ..> ProgrammeRobot : produit
    ParseurInstructions ..> Instruction : crée
    ProgrammeRobot o-- Instruction
    RobotFactory ..> Tondeuse : crée
    RobotFactory ..> Drone : crée

    ExecuteurInstructions --> Instruction : invoque
    Instruction <|.. InstructionDeplacementSol
    Instruction <|.. InstructionDrone
    InstructionDeplacementSol ..> IRobot : pilote
    InstructionDrone ..> Drone : pilote
    InstructionDrone ..> PilotageDroneService : ALLER, RETOUR

    IRobot <|.. Tondeuse
    IRobot <|.. Aspirateur
    IRobot --> StrategieDeplacement : utilise
    StrategieDeplacement <|.. StrategieTondeuse
    StrategieDeplacement <|.. DeplacementAspirateur
    StrategieTondeuse <|-- DeplacementRapide

    Drone --> StrategieDeplacementDrone : délègue
    Drone --> Perimetre : respecte
    PilotageDroneService --> Drone : pilote
```

**Comment le lire**, de haut en bas :

1. `Application` enchaîne les quatre étapes : lire le fichier, l'interpréter en `ProgrammeRobot`, créer le robot avec `RobotFactory`, puis exécuter ses instructions.
2. **Pattern Command** (paquet `Execution`) : `ExecuteurInstructions` invoque des `Instruction` sans connaître leur détail. Chaque instruction concrète pilote un robot.
3. **Pattern Strategy** (paquets `RobotsAuSol` et `RobotVolant`) : chaque robot délègue ses mouvements à sa stratégie, qui fait respecter ses limites. La tondeuse choisit `StrategieTondeuse` (une case) ou `DeplacementRapide` (deux cases) selon son mode.
4. **Pattern Factory** (paquet `Creation`) : `RobotFactory` est le seul endroit qui sait construire chaque type de robot.

`InstructionDrone` possède une méthode de fabrique par instruction : `decoller`, `atterrir`, `monter`, `descendre`, `tourner`, `volStationnaire`, `deplacerHorizontalement`, `deplacerDiagonalement`, `allerA` et `retourPointDeDepart`. Le diagramme n'en montre que trois.

Les rôles du pattern Command :

| Rôle Command | Classe |
|---|---|
| Commande | `Instruction<R>` |
| Commandes concrètes | `InstructionDeplacementSol` (`A`, `G`, `D`), `InstructionDrone` |
| Invocateur | `ExecuteurInstructions<R>` |
| Récepteur | le robot : `Tondeuse`, `Aspirateur` (via `IRobot`) ou `Drone` |
| Client | `ParseurInstructions`, qui crée les commandes à partir du texte |

## 2. Diagramme de séquence : exécution d'un fichier

Exemple d'une tondeuse. Pour chaque instruction, soit le déplacement réussit, soit l'exécution s'arrête avec un message qui indique l'instruction fautive.

```mermaid
sequenceDiagram
    autonumber
    participant App as Application
    participant Lect as LecteurFichier
    participant Interp as InterpreteurFichier
    participant Fab as RobotFactory
    participant Exec as ExecuteurInstructions
    participant Instr as Instruction
    participant Strat as StrategieTondeuse

    App->>Lect: lireLignes(chemin)
    Lect-->>App: lignes
    App->>Interp: interpreter(lignes)
    Interp-->>App: programmes
    App->>Fab: creer(programme)
    Fab-->>App: tondeuse
    App->>Exec: executer(instructions)

    loop pour chaque instruction
        Exec->>Instr: executer(tondeuse)
        Instr->>Strat: deplacer(tondeuse, A)
        alt déplacement possible
            Strat-->>Exec: position mise à jour
        else sortie de grille
            Strat-->>Exec: DeplacementException
            Exec-->>App: erreur « Instruction n°k (A) impossible »
        end
    end

    Exec-->>App: fin
```

Les erreurs de lecture (fichier absent, vide) et d'interprétation (structure incorrecte, instruction inconnue) arrivent aux étapes 1 à 4, avant la création du moindre robot : aucun robot n'est déplacé à partir d'un fichier invalide.

## 3. Justification des choix techniques

### 3.1 Séparer lecture, interprétation, création et exécution

Le code actuel mélange tout dans `dao.FileReader` (chemin en dur, lecture, et aucune interprétation). Découper le traitement en quatre étapes apporte trois choses :

- **des erreurs précises** : chaque étape a sa famille d'erreurs (fichier, syntaxe, type inconnu, déplacement), avec un message qui dit où le problème se trouve ;
- **des tests simples** : on teste l'interprétation avec une liste de chaînes, sans fichier, et l'exécution avec des instructions construites à la main, sans parseur ;
- **un travail en parallèle** : Nino (lecture et interprétation), Lilian (création) et Anass (exécution) ne travaillent pas dans les mêmes classes, et le contrat entre eux est fixé par `Instruction` et `ProgrammeRobot`.

### 3.2 Strategy (conservé du Sprint 1)

Chaque robot délègue ses mouvements à une stratégie (`StrategieTondeuse`, `DeplacementRapide`, `DeplacementAspirateur`, `StrategieDeplacementDrone`). Le Sprint 2 **ne modifie pas** ces stratégies : les instructions les appellent. Ainsi :

- les limites propres à chaque robot (bord de la grille, obstacles, périmètre 3D, état en vol) restent à un seul endroit, déjà testé ;
- la tondeuse et les autres robots se comportent exactement comme au Sprint 1, ce qui évite les régressions.

### 3.3 Command, pour les instructions

Chaque instruction du fichier devient un objet `Instruction` qui sait s'exécuter sur un robot.

- **Pourquoi** : sans Command, l'exécuteur contiendrait un grand `switch` sur le texte de l'instruction et sur le type de robot. Chaque nouvelle instruction obligerait à le modifier, et il deviendrait la classe la plus complexe du projet.
- **Ce que ça apporte** :
  - l'interprétation (créer les commandes) et l'exécution (les lancer) sont séparées dans le temps : on valide tout le fichier avant de déplacer un robot ;
  - l'exécuteur traite toutes les instructions de la même façon et peut indiquer le numéro et le libellé de celle qui échoue ;
  - une instruction se teste seule.
- **Pourquoi une interface générique `Instruction<R>`** : la tondeuse et l'aspirateur partagent `IRobot`, mais le drone a sa propre API (position 3D, périmètre). Le paramètre `R` permet à un même exécuteur de piloter les deux familles, sans forcer le drone à implémenter `IRobot`, ce qui l'obligerait à exposer une `Grille2D` qui n'a pas de sens pour lui. Le compilateur empêche aussi d'exécuter une `InstructionDrone` sur une tondeuse quand les types sont connus.
- **Alternatives écartées** :
  - un `enum` d'instructions avec une méthode abstraite : impossible de porter des paramètres différents (`MONTER 2`, `ALLER 3 3 2`) proprement ;
  - appeler directement le robot depuis le parseur : on mélangerait interprétation et exécution, et une erreur à la ligne 10 laisserait le robot déjà déplacé par les lignes 1 à 9.

### 3.4 Factory, pour la création des robots

`RobotFactory` associe un type lu dans le fichier (`TONDEUSE`, `DRONE`...) au robot à construire.

- **Pourquoi** : les constructeurs des robots sont très différents (`Tondeuse(maxX, maxY, x, y, sens, mode)` contre `Drone(Position3D, Perimetre, sens)`). Sans Factory, cette connaissance serait éparpillée dans le parseur ou dans `main`.
- **Ce que ça apporte** : un seul endroit pour ajouter un type de robot, et un seul endroit pour refuser un type inconnu avec un message explicite.

### 3.5 Principes SOLID

| Principe | Application |
|---|---|
| **S** : responsabilité unique | Une classe par étape : `LecteurFichier` lit, les parseurs interprètent, `RobotFactory` crée, `ExecuteurInstructions` enchaîne, chaque `Instruction` fait une opération, et les stratégies calculent les mouvements. |
| **O** : ouvert/fermé | Une nouvelle instruction est une nouvelle classe `Instruction` : l'exécuteur ne change pas. Un nouveau mode de déplacement est une nouvelle stratégie : le robot ne change pas (c'est déjà ainsi que `DeplacementRapide` a été ajouté). |
| **L** : substitution de Liskov | Toute `Instruction<R>` peut remplacer une autre dans l'exécuteur. `DeplacementRapide` remplace `StrategieTondeuse` sans changer les rotations ni le contrat (même exception en cas de sortie de grille). |
| **I** : ségrégation des interfaces | `Instruction` n'a qu'une méthode. Le drone n'est pas forcé d'implémenter `IRobot`, dont les méthodes de grille 2D ne le concernent pas. |
| **D** : inversion des dépendances | L'exécuteur dépend de l'abstraction `Instruction`, les robots dépendent de l'abstraction `StrategieDeplacement`, et l'interpréteur reçoit des lignes et non un fichier. |

### 3.6 Extensibilité : ce qu'il faut toucher

| Ajout | Classes à créer | Classes existantes à modifier |
|---|---|---|
| Une instruction de tondeuse (ex. demi-tour `U`) | aucune si elle passe par la stratégie (nouvelle valeur de `EDeplacement` gérée par `StrategieTondeuse`) | `EDeplacement`, `StrategieTondeuse`, une ligne dans `ParseurInstructions` |
| Une instruction de drone | une méthode de fabrique dans `InstructionDrone`, ou une nouvelle classe `Instruction<Drone>` | une ligne dans `ParseurInstructions` |
| Un type de robot | le modèle et sa stratégie, ses instructions | une entrée dans `RobotFactory`, le mot-clé d'en-tête dans `ParseurEnTete` |
| Un format de fichier (ex. JSON) | un nouvel interpréteur qui produit des `ProgrammeRobot` | aucune : création et exécution sont inchangées |

### 3.7 Limites connues

- `Drone` n'implémente pas d'interface commune avec les robots au sol, et `StrategieDeplacementDrone` est une classe concrète et pas une interface. `Instruction<R>` contourne le problème pour l'exécution ; une interface commune pourra être extraite si un deuxième robot volant apparaît.
- `Drone.monter` et `Drone.descendre` ne font rien, sans erreur, quand le mouvement est impossible. L'exécuteur ne peut donc pas le signaler. La vérification de compatibilité et d'erreurs d'exécution (T5) devra comparer la position avant et après, ou faire évoluer ces méthodes pour qu'elles lèvent une exception.
