# CLAUDE.md — TaskFlow CLI

> Source de vérité du projet. À consulter avant toute modification.

---

## 🎯 Vision du projet

**TaskFlow CLI** est un gestionnaire de tâches en ligne de commande en Java.
Objectif : montrer une architecture propre, des bonnes pratiques, et une qualité pro sur un projet concis.

**Public cible** : recruteurs tech / leads dev qui regardent un GitHub.

---

## 🏗️ Architecture

```
taskflow-cli/
├── src/main/java/com/taskflow/
│   ├── App.java                          # Point d'entrée, boucle principale
│   ├── model/
│   │   ├── Task.java                     # Entité tâche
│   │   ├── Priority.java                 # Enum LOW, MEDIUM, HIGH
│   │   └── Status.java                   # Enum TODO, IN_PROGRESS, DONE
│   ├── repository/
│   │   ├── TaskRepository.java           # Interface repository
│   │   └── JsonTaskRepository.java       # Implémentation JSON (Gson)
│   ├── service/
│   │   └── TaskService.java              # Logique métier
│   └── cli/
│       ├── CommandParser.java            # Parse les commandes utilisateur
│       └── ConsoleRenderer.java          # Affichage formaté + couleurs
├── src/test/java/com/taskflow/
│   ├── model/
│   │   └── TaskTest.java
│   ├── repository/
│   │   └── JsonTaskRepositoryTest.java
│   └── service/
│       └── TaskServiceTest.java
├── data/
│   └── tasks.json                        # Fichier de persistance (auto-généré)
├── pom.xml
├── README.md
├── CLAUDE.md                             # Ce fichier
└── .github/
    └── workflows/
        └── ci.yml                        # GitHub Actions CI
```

### Principes d'architecture

- **Séparation stricte** : model → repository → service → cli
- **Dépendances à sens unique** : cli → service → repository → model
- **Repository Pattern** : interface `TaskRepository` + implémentation `JsonTaskRepository`
- **Aucune logique métier dans le CLI** : le CLI appelle le service, point.
- **Aucun System.out dans service/repository** : seul `ConsoleRenderer` gère l'affichage

---

## 📦 Modèle de données

### Task.java

```
Champs :
- String id            → UUID généré automatiquement
- String title         → Titre de la tâche (obligatoire, non vide)
- String description   → Description optionnelle (peut être null)
- Priority priority    → LOW | MEDIUM | HIGH (défaut: MEDIUM)
- Status status        → TODO | IN_PROGRESS | DONE (défaut: TODO)
- LocalDateTime createdAt   → Date de création (auto)
- LocalDateTime updatedAt   → Date de dernière modification (auto)
```

### Priority.java (enum)

```
LOW, MEDIUM, HIGH
```

Chaque valeur a un label d'affichage et une couleur ANSI associée :
- LOW → vert
- MEDIUM → jaune
- HIGH → rouge

### Status.java (enum)

```
TODO, IN_PROGRESS, DONE
```

Chaque valeur a un label d'affichage :
- TODO → "📋 To Do"
- IN_PROGRESS → "🔧 In Progress"
- DONE → "✅ Done"

---

## 🗄️ Repository

### Interface TaskRepository

```java
List<Task> findAll();
Optional<Task> findById(String id);
Task save(Task task);          // Crée ou met à jour
void deleteById(String id);
List<Task> findByStatus(Status status);
List<Task> findByPriority(Priority priority);
```

### JsonTaskRepository (implémentation)

- Persiste dans `data/tasks.json`
- Utilise **Gson** pour la sérialisation/désérialisation
- Charge tout le fichier en mémoire au démarrage (List<Task> en interne)
- Écrit tout le fichier à chaque modification (simple et suffisant pour un CLI)
- Crée le fichier et le dossier `data/` s'ils n'existent pas
- Gère les `LocalDateTime` via un TypeAdapter Gson custom

---

## ⚙️ Service — Logique métier

### TaskService

Dépend de `TaskRepository` (injection par constructeur).

**Méthodes :**

| Méthode | Description | Règles |
|---|---|---|
| `addTask(title, description, priority)` | Crée une tâche | Title obligatoire et non vide, sinon `IllegalArgumentException` |
| `listTasks(filterStatus, filterPriority, sortBy)` | Liste avec filtres optionnels | Tous les filtres sont `Optional`. Tri par : `date` (défaut), `priority`, `status` |
| `updateStatus(id, newStatus)` | Change le statut | Vérifie que la tâche existe, sinon `TaskNotFoundException` |
| `updateTask(id, title, description, priority)` | Modifie une tâche | Seuls les champs non-null sont mis à jour. Met à jour `updatedAt` |
| `deleteTask(id)` | Supprime une tâche | Vérifie que la tâche existe, sinon `TaskNotFoundException` |
| `getStats()` | Retourne des stats | Nombre par statut, nombre total, pourcentage complété |

### Exceptions custom

- `TaskNotFoundException` (extends `RuntimeException`) → tâche introuvable par ID

---

## 🖥️ CLI — Commandes

### CommandParser

Parse l'input utilisateur et dispatche vers le bon appel de `TaskService`.

### Commandes disponibles

```
add <title> [-d description] [-p low|medium|high]
    → Ajoute une tâche

list [-s todo|inprogress|done] [-p low|medium|high] [--sort date|priority|status]
    → Liste les tâches avec filtres optionnels

done <id>
    → Marque une tâche comme DONE

progress <id>
    → Marque une tâche comme IN_PROGRESS

edit <id> [-t title] [-d description] [-p low|medium|high]
    → Modifie une tâche

delete <id>
    → Supprime une tâche (avec confirmation "y/n")

stats
    → Affiche les statistiques

help
    → Affiche l'aide

exit
    → Quitte l'application
```

### ID raccourci

Les IDs UUID sont longs. On permet à l'utilisateur de taper **les 4-5 premiers caractères** de l'ID pour matcher une tâche (tant que c'est unique). Si ambiguïté → message d'erreur listant les candidats.

### ConsoleRenderer

Gère tout l'affichage :
- Tableau formaté pour le `list` avec colonnes alignées
- Couleurs ANSI (priorité + statut)
- Messages de succès en vert, erreurs en rouge
- Barre de progression ASCII pour les stats
- Bannière ASCII "TaskFlow" au lancement

---

## 🧪 Tests

### Stratégie

- **Tests unitaires** avec JUnit 5
- **Couverture cible** : model + service + repository
- Pas de tests du CLI (trop couplé à System.in/out, pas prioritaire)

### Tests clés

**TaskTest :**
- Création avec valeurs par défaut
- Validation du titre non vide

**JsonTaskRepositoryTest :**
- Save + findAll round-trip
- Delete une tâche
- Fichier créé automatiquement si absent
- Utilise un fichier temporaire (`@TempDir`)

**TaskServiceTest :**
- Add avec titre valide / invalide
- List avec filtres
- Update statut d'une tâche existante / inexistante
- Delete d'une tâche existante / inexistante
- Stats calculées correctement

---

## 🔧 Stack technique

| Outil | Version | Usage |
|---|---|---|
| Java | 17+ | Langage |
| Maven | 3.9+ | Build & dépendances |
| Gson | 2.10+ | Sérialisation JSON |
| JUnit 5 | 5.10+ | Tests |
| GitHub Actions | — | CI (build + tests) |

### Dépendances Maven (pom.xml)

```xml
<dependencies>
    <!-- JSON -->
    <dependency>
        <groupId>com.google.code.gson</groupId>
        <artifactId>gson</artifactId>
        <version>2.10.1</version>
    </dependency>
    <!-- Tests -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.10.2</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## 📝 Conventions

- **Nommage** : camelCase pour méthodes/variables, PascalCase pour classes
- **Javadoc** : sur toutes les méthodes publiques
- **Pas de `var`** : types explicites pour la lisibilité
- **Pas de magic strings** : constantes ou enums uniquement
- **Commits** : format conventionnel → `feat:`, `fix:`, `test:`, `docs:`, `refactor:`

---

## 📋 Plan de développement (ordre)

1. **Setup** : Maven project, pom.xml, structure de dossiers
2. **Model** : Task, Priority, Status + tests
3. **Repository** : Interface + JsonTaskRepository + tests
4. **Service** : TaskService + TaskNotFoundException + tests
5. **CLI** : CommandParser + ConsoleRenderer + App.java
6. **Polish** : README avec GIF, GitHub Actions CI, vérification finale
