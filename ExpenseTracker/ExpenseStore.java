import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExpenseStore {
    private static final Path EXPENSES_FILE = Path.of("expenses.json");
    private static final Path BUDGETS_FILE = Path.of("budgets.txt");

    public List<Expense> loadExpenses() throws Exception {
        List<Expense> expenses = new ArrayList<>();

        if (!Files.exists(EXPENSES_FILE)) {
            return expenses;
        }

        for (String raw : Files.readAllLines(EXPENSES_FILE, StandardCharsets.UTF_8)) {
            String line = raw.trim();
            if (!line.startsWith("{")) {
                continue;
            }
            int id = Integer.parseInt(extractRaw(line, "id"));
            LocalDate date = LocalDate.parse(extractString(line, "date"));
            String description = extractString(line, "description");
            BigDecimal amount = new BigDecimal(extractString(line, "amount"));
            String category = extractString(line, "category");
            expenses.add(new Expense(id, date, description, amount, category));
        }
        return expenses;
    }

    public void saveExpenses(List<Expense> expenses) throws IOException {
        StringBuilder sb = new StringBuilder("[\n");

        for (int i = 0; i < expenses.size(); i++) {
            sb.append(expenses.get(i).toJsonLine());

            if (i < expenses.size() - 1) {
                sb.append(",");
            }

            sb.append("\n");
        }

        sb.append("]\n");

        Files.writeString(EXPENSES_FILE, sb.toString(), StandardCharsets.UTF_8);
    }

    public Map<String, BigDecimal> loadBudgets() throws IOException {
        Map<String, BigDecimal> budgets = new LinkedHashMap<>();

        if (!Files.exists(BUDGETS_FILE)) {
            return budgets;
        }

        for (String line : Files.readAllLines(BUDGETS_FILE, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();

            int eq = trimmed.indexOf('=');
            if (eq > 0) {
                budgets.put(trimmed.substring(0, eq), new BigDecimal(trimmed.substring(eq + 1)));
            }
        }

        return budgets;
    }

    public void saveBudgets(Map<String, BigDecimal> budgets) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, BigDecimal> entry : budgets.entrySet()) {
            sb.append(entry.getKey()).append("=").append(entry.getValue().toPlainString()).append("\n");
        }
        Files.writeString(BUDGETS_FILE, sb.toString(), StandardCharsets.UTF_8);
    }

    public void exportCsv(List<Expense> expenses, Path outputFile) throws IOException {
        StringBuilder sb = new StringBuilder("ID,Date,Description,Amount,Category\n");
        for (Expense e : expenses) {
            sb.append(e.toCsvLine()).append("\n");
        }
        Files.writeString(outputFile, sb.toString(), StandardCharsets.UTF_8);
    }

    private static String extractRaw(String json, String key) {
        int start = findValueStart(json, key);
        int end = start;
        while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') {
            end++;
        }
        return json.substring(start, end).trim().replace("\"", "");
    }

    private static String extractString(String json, String key) {
        int start = findValueStart(json, key);
        if (start < json.length() && json.charAt(start) == '"') {
            start++;
        } else {
            return extractRaw(json, key);
        }
        StringBuilder result = new StringBuilder();
        boolean escaped = false;
        for (int i = start; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (escaped) {
                result.append(ch);
                escaped = false;
            } else if (ch == '\\') {
                escaped = true;
            } else if (ch == '"') {
                break;
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    private static int findValueStart(String json, String key) {
        String quotedKey = "\"" + key + "\"";
        int keyIndex = json.indexOf(quotedKey);
        if (keyIndex < 0) {
            throw new IllegalArgumentException("Missing JSON field: " + key);
        }
        int colonIndex = json.indexOf(':', keyIndex + quotedKey.length());
        if (colonIndex < 0) {
            throw new IllegalArgumentException("Malformed JSON field: " + key);
        }
        int i = colonIndex + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) {
            i++;
        }
        return i;
    }
}