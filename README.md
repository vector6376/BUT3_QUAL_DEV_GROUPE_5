# Pilotage des robots

Le projet permet de piloter une tondeuse, un aspirateur ou un drone à partir d’un fichier de paramètres. Le fichier est lu, puis les instructions sont exécutées dans l’ordre.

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

Sans chemin, le programme utilise `src/main/resources/tondeuse.txt`. Il affiche la position finale de chaque robot. En cas d’erreur de lecture, de format ou d’exécution, il affiche un message et renvoie le code 1.

Dans `src/main/resources/demos/`, les fichiers `erreur_syntaxe.txt`, `erreur_type_inconnu.txt` et `erreur_instruction_incompatible.txt` permettent d’essayer les cas d’erreur. Le fichier `tondeuse_standard_rapide.txt` montre aussi ce qui se passe quand une tondeuse sort de la grille en mode rapide.

## Organisation

- `dao` lit les fichiers de paramètres.
- `parseur` transforme les lignes en programmes et instructions.
- `factory` crée le robot correspondant au type demandé.
- `commande` exécute les instructions dans l’ordre.
- `strategie` et `modele` gèrent les déplacements et les limites des robots.

Les choix d’architecture et les diagrammes sont dans [architecture](docs/architecture.md) et [conception](docs/conception.md).

## Suivi du projet

- [Tableau Trello](https://trello.com/b/u2v5Mipv/but3qualdevgroupe5)
- [SonarQube Cloud](https://sonarcloud.io/project/overview?id=vector6376_BUT3_QUAL_DEV_GROUPE_5)
- [Référence T0](SPRINT2_T0.md)
- [Bilan Sprint 2](SPRINT2_BILAN.md)
- [Notes de revue des PR](docs/revues-sprint2.md)
- [Historique des mesures du Sprint 1](docs/strategie-sprint1.md)

La CI compile le projet, lance les tests et génère le rapport JaCoCo. L’analyse SonarQube Cloud tourne sur les PR et sur `main`.
