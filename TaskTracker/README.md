# Task Manager CLI (Java)

A zero-dependency command-line task tracker written in Java that stores tasks locally in `tasks.json`. Built as a solution for the roadmap.sh Task Tracker project.

## Features

- Add, update, and delete tasks from the command line
- Track task status across `todo`, `in-progress`, and `done`
- Filter listed tasks by status or view all tasks at once
- Persist tasks in a local `tasks.json` file using built-in `java.nio.file` and `java.time` APIs (no external libraries)
- Record `createdAt` and `updatedAt` timestamps in ISO local date-time format

## Project Structure

- `TaskManagerApp.java` — CLI entry point that parses command-line arguments and runs commands
- `Task.java` — Task model with status/description updates and JSON serialization/deserialization
- `SaveTask.java` — Reads and writes the task list to `tasks.json`
- `Status.java` — Enum defining `TODO` (`todo`), `IN_PROGRESS` (`in-progress`), and `DONE` (`done`)

## Requirements

- Java JDK installed and available on your `PATH` (uses text blocks and switch expressions)

## Compile and Run

Open a terminal inside the project directory and compile all `.java` files:

```bash
javac *.java
```

Run commands with `java TaskManagerApp`:

```bash
# Show usage help
java TaskManagerApp

# Add tasks
java TaskManagerApp add "Buy groceries"
java TaskManagerApp add "Finish Java CLI project"

# Update a task description
java TaskManagerApp update 1 "Buy groceries and milk"

# Change task status
java TaskManagerApp mark-in-progress 1
java TaskManagerApp mark-done 2

# List all tasks or filter by status
java TaskManagerApp list
java TaskManagerApp list todo
java TaskManagerApp list in-progress
java TaskManagerApp list done

# Delete a task
java TaskManagerApp delete 2
```

## Command Reference

| Command | Description |
| --- | --- |
| `add "<description>"` | Creates a new task with status `todo` and an incremented ID |
| `update <id> "<description>"` | Updates the description and `updatedAt` timestamp of a task |
| `delete <id>` | Removes the task with the given ID |
| `mark-in-progress <id>` | Marks the task status as `in-progress` |
| `mark-done <id>` | Marks the task status as `done` |
| `list [todo\|in-progress\|done]` | Lists all tasks, or only tasks matching the given status |

## Data Storage

Tasks are saved automatically in `tasks.json` in the current working directory:

```json
[
  {
    "id": 1,
    "description": "Buy groceries and milk",
    "status": "in-progress",
    "createdAt": "2026-12-25T10:30:00",
    "updatedAt": "2026-12-25T10:35:00"
  }
]
```

Both `*.class` and `tasks.json` are excluded in `.gitignore` so compiled files and local task data stay out of version control.
