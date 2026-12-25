import java.util.ArrayList;
import java.util.List;

public class EventParser {
	public List<GitHubEvent> parseEvents(String json) {
		List<GitHubEvent> events = new ArrayList<>();
		if (json == null) {
			return events;
		}

		String trimmed = json.trim();
		if (trimmed.isEmpty() || "[]".equals(trimmed)) {
			return events;
		}

		for (String eventObject : splitTopLevelObjects(trimmed)) {
			String type = extractStringField(eventObject, "type", 0);
			if (type.isEmpty()) {
				continue;
			}

			String repoBlock = extractObjectField(eventObject, "repo");
			String repoName = extractStringField(repoBlock, "name", 0);
			if (repoName.isEmpty()) {
				repoName = "unknown-repository";
			}

			String payloadBlock = extractObjectField(eventObject, "payload");
			String action = extractStringField(payloadBlock, "action", 0);
			String refType = extractStringField(payloadBlock, "ref_type", 0);
			int commitCount = extractCommitCount(payloadBlock);

			events.add(new GitHubEvent(type, repoName, action, commitCount, refType));
		}

		return events;
	}

	private List<String> splitTopLevelObjects(String jsonArray) {
		List<String> objects = new ArrayList<>();

		boolean inString = false;
		boolean escaped = false;
		int depth = 0;
		int objectStart = -1;

		for (int i = 0; i < jsonArray.length(); i++) {
			char ch = jsonArray.charAt(i);

			if (escaped) {
				escaped = false;
				continue;
			}
			if (ch == '\\' && inString) {
				escaped = true;
				continue;
			}
			if (ch == '"') {
				inString = !inString;
				continue;
			}
			if (inString) {
				continue;
			}

			if (ch == '{') {
				if (depth == 0) {
					objectStart = i;
				}
				depth++;
			} else if (ch == '}') {
				depth--;
				if (depth == 0 && objectStart != -1) {
					objects.add(jsonArray.substring(objectStart, i + 1));
					objectStart = -1;
				}
			}
		}
		return objects;
	}

	private String extractObjectField(String json, String fieldName) {
		
		int valueStart = findFieldValueStart(json, fieldName, 0);

		if (valueStart == -1 || json.charAt(valueStart) != '{') {
			return "";
		}

		boolean inString = false;
		boolean escaped = false;
		int depth = 0;

		for (int i = valueStart; i < json.length(); i++) {
			char ch = json.charAt(i);
			if (escaped) {
				escaped = false;
				continue;
			}
			if (ch == '\\' && inString) {
				escaped = true;
				continue;
			}
			if (ch == '"') {
				inString = !inString;
				continue;
			}
			if (inString) {
				continue;
			}
			if (ch == '{') {
				depth++;
			} else if (ch == '}') {
				depth--;
				if (depth == 0) {
					return json.substring(valueStart, i + 1);
				}
			}
		}
		return "";
	}

	private int extractCommitCount(String payloadBlock) {
		int sizeStart = findFieldValueStart(payloadBlock, "size", 0);
		if (sizeStart != -1) {
			int end = sizeStart;
			while (end < payloadBlock.length() && Character.isDigit(payloadBlock.charAt(end))) {
				end++;
			}
			if (end > sizeStart) {
				return Integer.parseInt(payloadBlock.substring(sizeStart, end));
			}
		}

		int commitsStart = findFieldValueStart(payloadBlock, "commits", 0);
		if (commitsStart == -1 || payloadBlock.charAt(commitsStart) != '[') {
			return 0;
		}

		boolean inString = false;
		boolean escaped = false;
		int arrayDepth = 0;
		int objectDepth = 0;
		int count = 0;

		for (int i = commitsStart; i < payloadBlock.length(); i++) {
			char ch = payloadBlock.charAt(i);
			if (escaped) {
				escaped = false;
				continue;
			}
			if (ch == '\\' && inString) {
				escaped = true;
				continue;
			}
			if (ch == '"') {
				inString = !inString;
				continue;
			}
			if (inString) {
				continue;
			}
			if (ch == '[') {
				arrayDepth++;
			} else if (ch == ']') {
				arrayDepth--;
				if (arrayDepth == 0) {
					break;
				}
			} else if (ch == '{' && arrayDepth == 1) {
				if (objectDepth == 0) {
					count++;
				}
				objectDepth++;
			} else if (ch == '}' && arrayDepth == 1) {
				objectDepth--;
			}
		}
		return count;
	}

	private String extractStringField(String json, String fieldName, int fromIndex) {
		int valueStart = findFieldValueStart(json, fieldName, fromIndex);
		if (valueStart == -1 || json.charAt(valueStart) != '"') {
			return "";
		}

		StringBuilder result = new StringBuilder();
		boolean escaped = false;

		for (int i = valueStart + 1; i < json.length(); i++) {
			char ch = json.charAt(i);
			if (escaped) {
				result.append(ch);
				escaped = false;
				continue;
			}
			if (ch == '\\') {
				escaped = true;
				continue;
			}
			if (ch == '"') {
				return result.toString();
			}
			result.append(ch);
		}
		return result.toString();
	}

	private int findFieldValueStart(String json, String fieldName, int fromIndex) {
		if (json == null || json.isEmpty()) {
			return -1;
		}

		String keyToken = "\"" + fieldName + "\"";
		boolean inString = false;
		boolean escaped = false;
		int depth = 0;

		for (int i = fromIndex; i < json.length(); i++) {
			char ch = json.charAt(i);
			if (escaped) {
				escaped = false;
				continue;
			}
			if (ch == '\\' && inString) {
				escaped = true;
				continue;
			}
			if (ch == '"') {
				if (!inString && depth == 1 && json.startsWith(keyToken, i)) {
					int colon = skipWhitespace(json, i + keyToken.length());
					if (colon < json.length() && json.charAt(colon) == ':') {
						int valStart = skipWhitespace(json, colon + 1);
						return valStart < json.length() ? valStart : -1;
					}
				}
				inString = !inString;
				continue;
			}
			if (inString) {
				continue;
			}
			if (ch == '{' || ch == '[') {
				depth++;
			} else if (ch == '}' || ch == ']') {
				depth--;
			}
		}
		return -1;
	}

	private int skipWhitespace(String text, int index) {
		int i = index;
		while (i < text.length() && Character.isWhitespace(text.charAt(i))) {
			i++;
		}
		return i;
	}
}
