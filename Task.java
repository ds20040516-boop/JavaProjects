import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Task {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final int id;
    private String description;
    private Status status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Task(int id, String description) {
        this.id = id;
        this.description = description;
        this.status = Status.TODO;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public Task(int id, String description, Status status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public Status getStatus() {
        return status;
    }

    public void updateDescription(String newDescription) {
        this.description = newDescription;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateStatus(Status newStatus) {
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    public String toJson() {
        return String.format("""
                {
                  "id": %d,
                  "description": "%s",
                  "status": "%s",
                  "createdAt": "%s",
                  "updatedAt": "%s"
                }""",
                id,
                escapeJson(description),
                status.getLabel(),
                createdAt.format(FORMATTER),
                updatedAt.format(FORMATTER));
    }

    public static Task fromJson(String jsonObject) {
        int id = Integer.parseInt(extractValue(jsonObject, "id"));
        String description = unescapeJson(extractValue(jsonObject, "description"));
        Status status = Status.fromString(extractValue(jsonObject, "status"));
        LocalDateTime createdAt = LocalDateTime.parse(extractValue(jsonObject, "createdAt"), FORMATTER);
        LocalDateTime updatedAt = LocalDateTime.parse(extractValue(jsonObject, "updatedAt"), FORMATTER);
        return new Task(id, description, status, createdAt, updatedAt);
    }

    private static String extractValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int start = json.indexOf(searchKey) + searchKey.length();
        while (json.charAt(start) == ' ')
            start++;

        if (json.charAt(start) == '"') {
            int end = start + 1;
            while (end < json.length()) {
                if (json.charAt(end) == '"' && json.charAt(end - 1) != '\\')
                    break;
                end++;
            }
            return json.substring(start + 1, end);
        } else {
            int end = start;
            while (end < json.length() && Character.isDigit(json.charAt(end)))
                end++;
            return json.substring(start, end);
        }
    }

    private static String escapeJson(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescapeJson(String text) {
        return text.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    @Override
    public String toString() {
        return String.format("[%d] (%s) %s | Updated: %s",
                id, status.getLabel(), description, updatedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }
}
