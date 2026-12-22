# Conception : diagrammes UML et justification des choix (Sprint 2)

Ce document couvre la tâche T2 du Sprint 2 (US14). Il complète [architecture.md](architecture.md), qui analyse le fichier de paramétrage et décrit les quatre étapes du traitement : lecture, interprétation, création, exécution.

Les diagrammes sont écrits en [Mermaid](https://mermaid.js.org/) : GitHub les affiche directement, et ils restent modifiables comme du texte, dans le même commit que le code.

Légende : les classes marquées `<<Sprint 2>>` sont à créer pendant ce sprint ; les autres existent déjà depuis le Sprint 1.

## 1. Diagramme de classes

### 1.1 Vue d'ensemble de la chaîne

```mermaid
classDiagram
    direction LR

    class Application {
        <<Sprint 2>>
        +main(String[] args)$
    }
    class LecteurFichier {
        <<Sprint 2>>
        +lireLignes(Path chemin) List~String~
    }
    class InterpreteurFichier {
        <<Sprint 2>>
        +interpreter(List~String~ lignes) List~ProgrammeRobot~
    }
    class ParseurEnTete {
        <<Sprint 2>>
    }
    class ParseurInstructions {
        <<Sprint 2>>
    }
    class ProgrammeRobot {
        <<Sprint 2>>
        +getType() String
        +getParametres() List~String~
        +getInstructions() List~Instruction~
    }
    class RobotFactory {
        <<Sprint 2>>
        +creer(ProgrammeRobot programme) Object
    }
    class ExecuteurInstructions~R~ {
        <<Sprint 2>>
        -R robot
        +executer(List~Instruction~ instructions)
    }
    class Instruction~R~ {
        <<interface>>
        +executer(R robot)
    }

    Application ..> LecteurFichier : 1. lit
    Application ..> InterpreteurFichier : 2. interprète
    Application ..> RobotFactory : 3. crée
    Application ..> ExecuteurInstructions : 4. exécute
    InterpreteurFichier --> ParseurEnTete
    InterpreteurFichier --> ParseurInstructions
    InterpreteurFichier ..> ProgrammeRobot : produit
    ParseurInstructions ..> Instruction : crée
    ProgrammeRobot o-- "*" Instruction
    RobotFactory ..> ProgrammeRobot : lit
    ExecuteurInstructions ..> Instruction : invoque
```

Les dépendances vont toutes dans le même sens. `Application` connaît les quatre étapes, mais aucune étape ne connaît la suivante. L'exécuteur ne dépend que de l'interface `Instruction`.

### 1.2 Pattern Command : instructions et exécution

```mermaid
classDiagram
    direction TB

    class Instruction~R~ {
        <<interface>>
        +executer(R robot)
    }
    class InstructionDeplacementSol {
        <<Sprint 2>>
        -EDeplacement commande
        +executer(IRobot robot)
    }
    class InstructionDrone {
        <<Sprint 2>>
        -String libelle
        +decoller()$ InstructionDrone
        +atterrir()$ InstructionDrone
        +monter(int distance)$ InstructionDrone
        +descendre(int distance)$ InstructionDrone
        +tourner()$ InstructionDrone
        +volStationnaire()$ InstructionDrone
        +deplacerHorizontalement(int dx, int dy)$ InstructionDrone
        +deplacerDiagonalement(int dx, int dy, int dz)$ InstructionDrone
        +allerA(int x, int y, int z)$ InstructionDrone
        +retourPointDeDepart()$ InstructionDrone
        +executer(Drone drone)
    }
    class ExecuteurInstructions~R~ {
        <<Sprint 2>>
        -R robot
        +executer(List~Instruction~ instructions)
    }
    class IRobot {
        <<interface>>
    }
    class Drone
    class PilotageDroneService {
        +allerA(int x, int y, int z)
        +retourPointDeDepart()
    }

    Instruction <|.. InstructionDeplacementSol : R = IRobot
    Instruction <|.. InstructionDrone : R = Drone
    ExecuteurInstructions ..> Instruction : invoque
    InstructionDeplacementSol ..> IRobot : reçoit
    InstructionDrone ..> Drone : reçoit
    InstructionDrone ..> PilotageDroneService : ALLER, RETOUR
```

Les rôles du pattern :

| Rôle Command | Classe |
|---|---|
| Commande | `Instruction<R>` |
| Commandes concrètes | `InstructionDeplacementSol` (`A`, `G`, `D`), `InstructionDrone` |
| Invocateur | `ExecuteurInstructions<R>` |
| Récepteur | le robot : `Tondeuse`, `Aspirateur` (via `IRobot`) ou `Drone` |
| Client | `ParseurInstructions`, qui crée les commandes à partir du texte |

### 1.3 Modèle et pattern Strategy (existant, réutilisé sans modification)

```mermaid
classDiagram
    direction TB

    class IRobot {
        <<interface>>
        +getSens() EDirection
        +setSens(EDirection sens)
        +getCaseFinale() Case
        +setCaseFinale(Case caseFinale)
        +getGrille() Grille2D
        +getStrategieDeplacement() StrategieDeplacement
    }
    class Tondeuse {
        -EModeDeplacement modeDeplacement
        +setModeDeplacement(EModeDeplacement mode)
    }
    class Aspirateur
    class StrategieDeplacement {
        <<interface>>
        +deplacer(IRobot robot, EDeplacement commande)
    }
    class StrategieTondeuse {
        #nombreCasesParAvance() int
    }
    class DeplacementRapide {
        #nombreCasesParAvance() int
    }
    class DeplacementAspirateur
    class RobotManager {
        +deplacement(EDeplacement commande)
    }
    class Grille2D {
        +getCase(int x, int y) Case
        +ajouterObstacle(int x, int y)
    }

    class Drone {
        -Position3D position
        -boolean enVol
        +decoller()
        +atterrir()
        +monter(int distance)
        +descendre(int distance)
        +tourner()
        +volStationnaire()
        +deplacerHorizontalement(int dx, int dy)
        +deplacerDiagonalement(int dx, int dy, int dz)
    }
    class StrategieDeplacementDrone {
        +deplacerHorizontalement(Drone drone, int dx, int dy)
        +deplacerDiagonalement(Drone drone, int dx, int dy, int dz)
    }
    class Perimetre {
        +contient(Position3D position) boolean
    }
    class Position3D
    class PilotageDroneService {
        +allerA(int x, int y, int z)
        +calculerTrajet(Position3D depart, Position3D cible) List~Position3D~
        +retourPointDeDepart()
    }

    IRobot <|.. Tondeuse
    IRobot <|.. Aspirateur
    StrategieDeplacement <|.. StrategieTondeuse
    StrategieTondeuse <|-- DeplacementRapide
    StrategieDeplacement <|.. DeplacementAspirateur
    Tondeuse --> StrategieDeplacement : selon le mode
    Aspirateur --> DeplacementAspirateur
    Tondeuse --> Grille2D
    Aspirateur --> Grille2D
    RobotManager --> IRobot

    Drone --> StrategieDeplacementDrone
    Drone --> Perimetre
    Drone --> Position3D
    PilotageDroneService --> Drone
```

## 2. Diagramme de séquence : exécution d'un fichier

Cas nominal pour une tondeuse, puis cas d'une instruction refusée.

```mermaid
sequenceDiagram
    autonumber
    actor Operateur as Opérateur
    participant App as Application
    participant Lecteur as LecteurFichier
    participant Interp as InterpreteurFichier
    participant Factory as RobotFactory
    participant Exec as ExecuteurInstructions
    participant Instr as InstructionDeplacementSol
    participant T as Tondeuse
    participant S as StrategieTondeuse

    Operateur->>App: lance avec le chemin du fichier
    App->>Lecteur: lireLignes(chemin)
    Lecteur-->>App: List<String> lignes
    App->>Interp: interpreter(lignes)
    Note over Interp: ParseurEnTete lit type et paramètres<br/>ParseurInstructions crée les Instruction
    Interp-->>App: List<ProgrammeRobot>

    loop pour chaque programme
        App->>Factory: creer(programme)
        Factory-->>App: Tondeuse
        App->>Exec: new ExecuteurInstructions(tondeuse)
        App->>Exec: executer(programme.getInstructions())
        loop pour chaque instruction
            Exec->>Instr: executer(tondeuse)
            Instr->>T: getStrategieDeplacement()
            T-->>Instr: StrategieTondeuse
            Instr->>S: deplacer(tondeuse, A)
            S->>T: setCaseFinale(nouvelle case)
        end
        Exec-->>App: fin normale
        App-->>Operateur: position finale du robot
    end

    alt instruction refusée (sortie de grille)
        S-->>Instr: DeplacementException
        Instr-->>Exec: DeplacementException
        Exec-->>App: DeplacementException("Instruction n°k (A) impossible : ...")
        App-->>Operateur: message d'erreur explicite
    end
```

Les erreurs de lecture (fichier absent, vide) et d'interprétation (structure incorrecte, instruction inconnue) sont levées aux étapes 2 et 4 du diagramme, avant la création du moindre robot : aucun robot n'est déplacé à partir d'un fichier invalide.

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
