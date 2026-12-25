import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class GitHubApiClient {
	private static final String BASE_URL = "https://api.github.com/users/";
	private final HttpClient httpClient;

	public GitHubApiClient() {
		this.httpClient = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(10))
				.build();
	}

	public String fetchEvents(String username) throws IOException, InterruptedException {

		String encodedUser = URLEncoder.encode(username.trim(), StandardCharsets.UTF_8);
		URI uri = URI.create(BASE_URL + encodedUser + "/events");

		HttpRequest request = HttpRequest.newBuilder()
				.uri(uri)
				.timeout(Duration.ofSeconds(15))
				.header("Accept", "application/vnd.github+json")
				.header("User-Agent", "github-activity-cli")
				.GET()
				.build();

		HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		int status = response.statusCode();

		if (status == 200) {
			return response.body();
		}
		if (status == 404) {
			throw new IOException("GitHub user '" + username + "' was not found (HTTP 404).");
		}
		if (status == 403 || status == 429) {
			throw new IOException("GitHub API rate limit reached (HTTP " + status + "). Try again later.");
		}
		
		throw new IOException("GitHub API request failed with HTTP status " + status + ".");
	}
}
