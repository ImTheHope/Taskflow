# TaskFlow CLI

A clean, minimalist task manager for the command line — built with Java 17.

[![CI](https://github.com/YOUR_USERNAME/taskflow-cli/actions/workflows/ci.yml/badge.svg)](https://github.com/YOUR_USERNAME/taskflow-cli/actions/workflows/ci.yml)

> **[Version francaise](README_FR.md)**

## Features

- **Full CRUD** — Add, list, edit, and delete tasks
- **Priorities** — LOW / MEDIUM / HIGH with color-coded output
- **Status tracking** — TODO > IN_PROGRESS > DONE
- **Smart filters** — Filter by status, priority, or sort by date
- **Short IDs** — Use just the first few characters of a task ID
- **Statistics** — Progress bar and breakdown by status
- **Bilingual** — English and French support
- **Persistent storage** — Tasks saved locally as JSON

## Installation & Setup

### Prerequisites
- **Java 17** or higher
- **Maven 3.8+**

### Build
```bash
git clone https://github.com/YOUR_USERNAME/taskflow-cli.git
cd taskflow-cli
mvn clean package
```

### Run
The executable JAR is located in the `target/` directory.

```bash
# Choice of language at startup
java -jar target/taskflow-cli-1.0.0.jar

# Skip prompt with flags
java -jar target/taskflow-cli-1.0.0.jar --lang=en
java -jar target/taskflow-cli-1.0.0.jar --lang=fr
```

> [!TIP]
> You can create an alias in your `.bashrc` or `.zshrc`:
> `alias tf='java -jar /path/to/taskflow-cli-1.0.0.jar'`

## Commands

| Command | Description |
|---|---|
| `add <title> [-d desc] [-p low\|medium\|high]` | Add a task |
| `add <title> low\|medium\|high` | Add a task (shorthand) |
| `list [-s todo\|inprogress\|done] [-p priority]` | List tasks |
| `done <id>` | Mark as done |
| `progress <id>` | Mark as in progress |
| `edit <id> [-t title] [-d desc] [-p priority]` | Edit a task |
| `delete <id>` | Delete a task |
| `stats` | Show statistics |
| `help` | Show help |
| `exit` | Quit |

## Example

```
  Choose language / Choisir la langue (en/fr): en

  +======================================+
  |         # TaskFlow CLI #              |
  |    Your tasks, under control.         |
  +======================================+

  taskflow> add Deploy to production high
  > Created: Deploy to production [a3f2c8e1]

  taskflow> add Write unit tests -d Cover service layer -p medium
  > Created: Write unit tests [7b4d9f12]

  taskflow> list
  ID       TITLE                          STATUS           PRIORITY   CREATED
  ------------------------------------------------------------------------------------
  a3f2c8e1 Deploy to production           [TODO]           High       2026-02-06 14:30
  7b4d9f12 Write unit tests               [TODO]           Medium     2026-02-06 14:31

  taskflow> done a3f2
  > Marked as done: Deploy to production [a3f2c8e1]

  taskflow> stats
  Task Statistics
  ------------------------------
  Total:           2
  To Do:           1
  In Progress:     0
  Done:            1

  Completion: ##########---------- 50.0%
```

## Architecture

```
com.taskflow
├── model/          -> Task, Priority, Status (domain objects)
├── repository/     -> TaskRepository interface + JSON implementation
├── service/        -> Business logic (TaskService)
├── cli/            -> Command parser + Console renderer
└── i18n/           -> Messages interface + EN/FR implementations
```

**Design principles:**
- Strict layer separation: `cli -> service -> repository -> model`
- Repository Pattern for persistence abstraction
- Strategy Pattern for internationalization
- No business logic in CLI layer
- No System.out outside of ConsoleRenderer

| Tool | Usage |
|---|---|
| Java 17 | Language |
| Maven | Build System |
| Gson | JSON Serialization |
| JUnit 5 | Unit Testing |
| GitHub Actions | CI Pipeline |

---

## Troubleshooting

### "JSON is corrupted" Warning
If you manually edit `data/tasks.json` and break the syntax, TaskFlow will start with an empty list to avoid crashing. To recover your data, fix the JSON syntax using a validator or delete the file to start fresh.

### ANSI Colors not showing
Ensure your terminal supports ANSI escape codes. On Windows, use PowerShell, Windows Terminal, or Git Bash for the best experience.

### Command flags not recognized
Flags must follow the command and its main argument.
- Correct: `add "My task" -p high`
- Incorrect: `add -p high "My task"`

## Running Tests

```bash
mvn test
```

## License

MIT
