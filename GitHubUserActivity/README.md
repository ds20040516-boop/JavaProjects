# GitHub User Activity CLI

A zero-dependency Java command-line tool that fetches recent public activity for any GitHub user from the GitHub Events API and prints formatted updates in the terminal. Built for the roadmap.sh GitHub User Activity project.

## Features

- Fetches recent public events from `https://api.github.com/users/<username>/events` using Java's built-in `java.net.http.HttpClient`
- Parses JSON responses with a custom brace-depth parser (`EventParser`) and zero external libraries
- Formats common events (`PushEvent`, `IssuesEvent`, `IssueCommentEvent`, `WatchEvent`, `ForkEvent`, `CreateEvent`, and `PullRequestEvent`) into readable lines
- Supports optional filtering by GitHub event type (such as `PushEvent` or `WatchEvent`)
- Handles invalid usernames (`HTTP 404`), API rate limits (`HTTP 403` / `429`), and network errors cleanly

## Project Structure

```text
GitHubUserActivity/
├── EventParser.java
├── GitHubApiClient.java
├── GitHubEvent.java
├── Main.java
├── github-activity.cmd
└── README.md
```

## Compile and Run

Compile all Java source files from inside `GitHubUserActivity`:

```bash
javac *.java
```

Run the CLI with a GitHub username:

```bash
java Main kamranahmedse
```

Or use the Windows launcher script:

```bat
github-activity kamranahmedse
```

Filter by event type (optional):

```bash
java Main kamranahmedse PushEvent
```

## Sample Output

```text
- Pushed 3 commits to kamranahmedse/developer-roadmap
- Opened a new issue in kamranahmedse/developer-roadmap
- Starred kamranahmedse/developer-roadmap
```
