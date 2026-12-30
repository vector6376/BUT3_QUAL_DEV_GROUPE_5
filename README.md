# Pilotage des robots

Ce projet Java lit un fichier de paramètres, interprète ses instructions et les exécute sur une tondeuse, un aspirateur ou un drone.

## Prérequis

- JDK 8 ou supérieur et Maven
- Le JDK 17 est utilisé dans la CI

## Compiler et tester

Depuis la racine du dépôt

```bash
mvn clean compile
mvn clean verify
```

`verify` lance les tests et génère le rapport JaCoCo dans `target/site/jacoco/index.html`.

## Exécuter un fichier

Après la compilation

```bash
java -cp target/classes start.LancerProgramme src/main/resources/tondeuse.txt
java -cp target/classes start.LancerProgramme src/main/resources/demos/drone_mission.txt
java -cp target/classes start.LancerProgramme src/main/resources/demos/aspirateur_demo.txt
```

Sans argument, le programme utilise `src/main/resources/tondeuse.txt`. Il affiche la position finale de chaque robot. Une erreur de lecture, de format ou d’exécution est affichée sur la sortie d’erreur et renvoie le code 1.

Les fichiers `erreur_syntaxe.txt`, `erreur_type_inconnu.txt` et `erreur_instruction_incompatible.txt` dans `src/main/resources/demos/` illustrent les erreurs attendues. La démonstration `tondeuse_standard_rapide.txt` montre aussi une sortie de grille en mode rapide.

## Organisation

- `dao` lit les fichiers de paramètres.
- `parseur` transforme les lignes en programmes et instructions.
- `factory` crée le robot correspondant au type demandé.
- `commande` exécute les instructions dans l’ordre.
- `strategie` et `modele` portent les déplacements et les limites des robots.

Les choix d’architecture et les diagrammes sont dans [architecture](docs/architecture.md) et [conception](docs/conception.md).

## Suivi du projet

- [Tableau Trello](https://trello.com/b/u2v5Mipv/but3qualdevgroupe5)
- [SonarQube Cloud](https://sonarcloud.io/project/overview?id=vector6376_BUT3_QUAL_DEV_GROUPE_5)
- [Référence T0](SPRINT2_T0.md)
- [Bilan Sprint 2](SPRINT2_BILAN.md)
- [Notes de revue des PR](docs/revues-sprint2.md)
- [Historique des mesures du Sprint 1](docs/strategie-sprint1.md)

La CI compile et teste le projet, produit JaCoCo et lance l’analyse SonarQube Cloud sur les PR et sur `main`.
