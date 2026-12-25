import java.util.List;
import java.util.Optional;

public class TaskManagerApp {
    private static final SaveTask saveTask = new SaveTask();

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String command = args[0].toLowerCase();
        List<Task> tasks = saveTask.loadTasks();

        try {
            switch (command) {
                case "add" -> addTask(args, tasks);
                case "update" -> updateTask(args, tasks);
                case "delete" -> deleteTask(args, tasks);
                case "mark-in-progress" -> changeTaskStatus(args, tasks, Status.IN_PROGRESS);
                case "mark-done" -> changeTaskStatus(args, tasks, Status.DONE);
                case "list" -> displayTasksByStatus(args, tasks);
                default -> {
                    System.out.println("Unknown command: " + command);
                    printUsage();
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Task ID must be a valid number.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void addTask(String[] args, List<Task> tasks) {
        if (args.length < 2 || args[1].isBlank()) {
            throw new IllegalArgumentException("Please provide a task description.");
        }
        int nextId = tasks.stream().mapToInt(Task::getId).max().orElse(0) + 1;
        Task newTask = new Task(nextId, args[1].trim());
        tasks.add(newTask);
        saveTask.saveTasks(tasks);
        System.out.println("Task added successfully (ID: " + nextId + ")");
    }

    private static void updateTask(String[] args, List<Task> tasks) {
        if (args.length < 3 || args[2].isBlank()) {
            throw new IllegalArgumentException("Usage: update <id> \"<new description>\"");
        }

        int id = Integer.parseInt(args[1]);
        Task task = findTaskById(tasks, id);

        task.updateDescription(args[2].trim());

        saveTask.saveTasks(tasks);
        System.out.println("Task updated successfully (ID: " + id + ")");
    }

    private static void deleteTask(String[] args, List<Task> tasks) {
        if (args.length < 2) {
            throw new IllegalArgumentException("Usage: delete <id>");
        }

        int id = Integer.parseInt(args[1]);
        boolean removed = tasks.removeIf(t -> t.getId() == id);

        if (!removed) {
            throw new IllegalArgumentException("Task not found with ID: " + id);
        }

        saveTask.saveTasks(tasks);
        System.out.println("Task deleted successfully (ID: " + id + ")");
    }

    private static void changeTaskStatus(String[] args, List<Task> tasks, Status newStatus) {
        if (args.length < 2) {
            throw new IllegalArgumentException("Please provide a task ID.");
        }

        int id = Integer.parseInt(args[1]);
        Task task = findTaskById(tasks, id);

        task.updateStatus(newStatus);
        saveTask.saveTasks(tasks);

        System.out.println("Task marked as " + newStatus.getLabel() + " (ID: " + id + ")");
    }

    private static void displayTasksByStatus(String[] args, List<Task> tasks) {
        Status filter = args.length >= 2 ? Status.fromString(args[1]) : null;
        List<Task> filtered = tasks.stream()
                .filter(t -> filter == null || t.getStatus() == filter)
                .toList();

        if (filtered.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        filtered.forEach(System.out::println);
    }

    private static Task findTaskById(List<Task> tasks, int id) {
        Optional<Task> match = tasks.stream().filter(t -> t.getId() == id).findFirst();
        return match.orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + id));
    }

    private static void printUsage() {
        System.out.println("""
                Usage: java TaskManagerApp <command> [arguments]
                Commands:
                  add "<description>"
                  update <id> "<description>"
                  delete <id>
                  mark-in-progress <id>
                  mark-done <id>
                  list [todo|in-progress|done]
                """);
    }
}
