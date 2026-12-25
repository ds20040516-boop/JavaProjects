
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SaveTask {
    private final Path filePath = Path.of("tasks.json");

    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return tasks;
        }

        try {
            String content = Files.readString(filePath).trim();

            if (content.length() <= 2)
                return tasks;

            // Strip outer brackets and split individual JSON objects
            String body = content.substring(1, content.length() - 1).trim();
            if (body.isEmpty())
                return tasks;

            String[] rawObjects = body.split("\\},\\s*\\{");
            for (String raw : rawObjects) {
                String cleanObj = raw.trim();

                if (!cleanObj.startsWith("{"))
                    cleanObj = "{" + cleanObj;

                if (!cleanObj.endsWith("}"))
                    cleanObj = cleanObj + "}";

                tasks.add(Task.fromJson(cleanObj));
            }

        } catch (IOException e) {
            System.err.println("Error reading tasks.json: " + e.getMessage());
        }

        return tasks;
    }

    public void saveTasks(List<Task> tasks) {
        String json = tasks.stream()
                .map(task -> task.toJson())
                .collect(Collectors.joining(",\n", "[\n", "\n]"));

        try {
            Files.writeString(filePath, json);
        } catch (IOException e) {
            System.err.println("Error saving tasks.json: " + e.getMessage());
        }
    }

}
