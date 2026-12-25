import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1 || args[0].trim().isEmpty()) {
            System.err.println("Usage: java Main <username> [event-type]");
            System.exit(1);
        }

        String username = args[0].trim();
        String eventFilter = args.length >= 2 ? args[1].trim() : "";

        GitHubApiClient client = new GitHubApiClient();
        EventParser parser = new EventParser();

        try {
            String rawJson = client.fetchEvents(username);
            List<GitHubEvent> events = parser.parseEvents(rawJson);

            int printed = 0;
            for (GitHubEvent event : events) {
                if (!eventFilter.isEmpty() && !event.getType().equalsIgnoreCase(eventFilter)) {
                    continue;
                }
                System.out.println(event.formatMessage());
                printed++;
            }

            if (printed == 0) {
                System.out.println("No recent public activity found for '" + username + "'.");
            }
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Error: Request was interrupted.");
            System.exit(1);
        }
    }
}
