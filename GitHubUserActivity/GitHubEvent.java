public class GitHubEvent {
        private final String type;
        private final String repoName;
        private final String action;
        private final int commitCount;
        private final String refType;

        public GitHubEvent(String type, String repoName, String action, int commitCount, String refType) {
                this.type = type;
                this.repoName = repoName;
                this.action = action;
                this.commitCount = commitCount;
                this.refType = refType;
        }

        public String getType() {
                return type;
        }

        public String getRepoName() {
                return repoName;
        }

        public String formatMessage() {
                switch (type) {
                        case "PushEvent" -> {
                                int count = Math.max(commitCount, 1);
                                String noun = count == 1 ? "commit" : "commits";
                                return "- Pushed " + count + " " + noun + " to " + repoName;
                        }
                        case "IssuesEvent" -> {
                                String issueVerb = capitalize(action.isEmpty() ? "updated" : action);
                                if ("Opened".equals(issueVerb)) {
                                        return "- Opened a new issue in " + repoName;
                                }
                                return "- " + issueVerb + " an issue in " + repoName;
                        }
                        case "IssueCommentEvent" -> {
                                return "- Commented on an issue in " + repoName;
                        }
                        case "WatchEvent" -> {
                                return "- Starred " + repoName;
                        }
                        case "ForkEvent" -> {
                                return "- Forked " + repoName;
                        }
                        case "CreateEvent" -> {
                                String createdWhat = refType.isEmpty() ? "resource" : refType;
                                return "- Created " + createdWhat + " in " + repoName;
                        }
                        case "PullRequestEvent" -> {
                                String prVerb = capitalize(action.isEmpty() ? "updated" : action);
                                return "- " + prVerb + " a pull request in " + repoName;
                        }
                        default -> {
                                return "- " + type + " in " + repoName;
                        }
                }
        }

        private String capitalize(String value) {
                if (value == null || value.isEmpty()) {
                        return "";
                }
                return Character.toUpperCase(value.charAt(0)) + value.substring(1);
        }
}
