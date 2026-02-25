# TaskFlow CLI

Un gestionnaire de taches minimaliste en ligne de commande — Java 17.

[![CI](https://github.com/YOUR_USERNAME/taskflow-cli/actions/workflows/ci.yml/badge.svg)](https://github.com/YOUR_USERNAME/taskflow-cli/actions/workflows/ci.yml)

> **[English version](README.md)**

## Fonctionnalites

- **CRUD complet** — Ajouter, lister, modifier et supprimer des taches
- **Priorites** — LOW / MEDIUM / HIGH avec couleurs dans le terminal
- **Suivi de statut** — TODO > IN_PROGRESS > DONE
- **Filtres intelligents** — Filtrer par statut, priorite ou trier par date
- **IDs courts** — Utiliser les premiers caracteres de l'ID suffit
- **Statistiques** — Barre de progression et repartition par statut
- **Bilingue** — Support anglais et francais
- **Persistance** — Taches sauvegardees localement en JSON

## Installation et Configuration

### Prerequis
- **Java 17** ou superieur
- **Maven 3.8+**

### Compilation
```bash
git clone https://github.com/YOUR_USERNAME/taskflow-cli.git
cd taskflow-cli
mvn clean package
```

### Lancement
Le fichier JAR executable se trouve dans le repertoire `target/`.

```bash
# Choix de la langue au demarrage
java -jar target/taskflow-cli-1.0.0.jar

# Passer la langue directement via les drapeaux
java -jar target/taskflow-cli-1.0.0.jar --lang=fr
java -jar target/taskflow-cli-1.0.0.jar --lang=en
```

> [!TIP]
> Vous pouvez creer un alias dans votre `.bashrc` ou `.zshrc` :
> `alias tf='java -jar /chemin/vers/taskflow-cli-1.0.0.jar'`

## Commandes

| Commande | Description |
|---|---|
| `add <titre> [-d desc] [-p low\|medium\|high]` | Ajouter une tache |
| `add <titre> low\|medium\|high` | Ajouter (raccourci) |
| `list [-s todo\|inprogress\|done] [-p priorite]` | Lister les taches |
| `done <id>` | Marquer comme termine |
| `progress <id>` | Marquer comme en cours |
| `edit <id> [-t titre] [-d desc] [-p priorite]` | Modifier une tache |
| `delete <id>` | Supprimer une tache |
| `stats` | Afficher les statistiques |
| `help` | Afficher l'aide |
| `exit` | Quitter |

## Exemple

```
  Choose language / Choisir la langue (en/fr): fr

  +======================================+
  |         # TaskFlow CLI #              |
  |    Vos taches, sous controle.         |
  +======================================+

  taskflow> add Deployer en production high
  > Cree: Deployer en production [a3f2c8e1]

  taskflow> add Ecrire les tests -d Couvrir le service -p medium
  > Cree: Ecrire les tests [7b4d9f12]

  taskflow> list
  ID       TITRE                          STATUT           PRIORITE   CREE LE
  ------------------------------------------------------------------------------------
  a3f2c8e1 Deployer en production         [A FAIRE]        Haute      2026-02-06 14:30
  7b4d9f12 Ecrire les tests               [A FAIRE]        Moyenne    2026-02-06 14:31

  taskflow> done a3f2
  > Marque comme termine: Deployer en production [a3f2c8e1]

  taskflow> stats
  Statistiques
  ------------------------------
  Total:           2
  A faire:         1
  En cours:        0
  Termine:         1

  Progression: ##########---------- 50.0%
```

## Architecture

```
com.taskflow
├── model/          -> Task, Priority, Status (objets du domaine)
├── repository/     -> Interface TaskRepository + implementation JSON
├── service/        -> Logique metier (TaskService)
├── cli/            -> Parseur de commandes + Affichage console
└── i18n/           -> Interface Messages + implementations EN/FR
```

**Principes de conception :**
- Separation stricte des couches : `cli -> service -> repository -> model`
- Repository Pattern pour l'abstraction de la persistance
- Strategy Pattern pour l'internationalisation
- Aucune logique metier dans la couche CLI
- Aucun System.out en dehors de ConsoleRenderer

| Outil | Usage |
|---|---|
| Java 17 | Langage |
| Maven | System de build |
| Gson | Serialisation JSON |
| JUnit 5 | Tests unitaires |
| GitHub Actions | Pipeline CI |

---

## Depannage

### Avertissement "JSON is corrupted"
Si vous modifiez manuellement `data/tasks.json` et cassez la syntaxe, TaskFlow demarrera avec une liste vide pour eviter de planter. Pour recuperer vos donnees, corrigez la syntaxe JSON ou supprimez le fichier pour repartir de zero.

### Les couleurs ANSI ne s'affichent pas
Assurez-vous que votre terminal supporte les codes d'echappement ANSI. Sur Windows, utilisez PowerShell, Windows Terminal ou Git Bash pour une meilleure experience.

### Drapeaux non reconnus
Les drapeaux doivent suivre la commande et son argument principal.
- Correct : `add "Ma tache" -p high`
- Incorrect : `add -p high "Ma tache"`

## Lancer les tests

```bash
mvn test
```

## Licence

MIT
