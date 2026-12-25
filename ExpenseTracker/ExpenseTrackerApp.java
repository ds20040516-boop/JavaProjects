import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ExpenseTrackerApp {
    private static final ExpenseStore store = new ExpenseStore();

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }
        String command = args[0].toLowerCase(Locale.ROOT);
        Map<String, String> flags = parseFlags(args);

        try {
            switch (command) {
                case "add" -> handleAdd(flags);
                case "update" -> handleUpdate(flags);
                case "delete" -> handleDelete(flags);
                case "list" -> handleList(flags);
                case "summary" -> handleSummary(flags);
                case "budget" -> handleBudget(flags);
                case "export" -> handleExport(flags);
                default -> {
                    System.out.println("Unknown command: " + command);
                    printUsage();
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    private static void handleAdd(Map<String, String> flags) throws Exception {
        String description = requireFlag(flags, "description");
        BigDecimal amount = parsePositiveAmount(requireFlag(flags, "amount"));
        String category = flags.getOrDefault("category", "General");

        List<Expense> expenses = store.loadExpenses();
        int nextId = expenses.stream().mapToInt(Expense::getId).max().orElse(0) + 1;
        LocalDate today = LocalDate.now();

        expenses.add(new Expense(nextId, today, description, amount, category));
        store.saveExpenses(expenses);
        System.out.println("Expense added successfully (ID: " + nextId + ")");
        checkBudgetWarning(expenses, today.getYear(), today.getMonthValue());
    }

    private static void handleUpdate(Map<String, String> flags) throws Exception {
        int id = parseId(requireFlag(flags, "id"));
        List<Expense> expenses = store.loadExpenses();
        Expense target = expenses.stream()
                .filter(e -> e.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Expense ID " + id + " not found."));

        if (!flags.containsKey("description") && !flags.containsKey("amount") && !flags.containsKey("category")) {
            throw new IllegalArgumentException(
                    "Provide at least one field to update (--description, --amount, --category).");
        }
        if (flags.containsKey("description")) {
            String desc = flags.get("description").trim();
            if (desc.isEmpty()) {
                throw new IllegalArgumentException("Description cannot be empty.");
            }
            target.setDescription(desc);
        }
        if (flags.containsKey("amount")) {
            target.setAmount(parsePositiveAmount(flags.get("amount")));
        }
        if (flags.containsKey("category")) {
            target.setCategory(flags.get("category"));
        }

        store.saveExpenses(expenses);
        System.out.println("Expense updated successfully (ID: " + id + ")");
        checkBudgetWarning(expenses, target.getDate().getYear(), target.getDate().getMonthValue());
    }

    private static void handleDelete(Map<String, String> flags) throws Exception {
        int id = parseId(requireFlag(flags, "id"));
        List<Expense> expenses = store.loadExpenses();
        boolean removed = expenses.removeIf(e -> e.getId() == id);
        if (!removed) {
            throw new IllegalArgumentException("Expense ID " + id + " not found.");
        }
        store.saveExpenses(expenses);
        System.out.println("Expense deleted successfully");
    }

    private static void handleList(Map<String, String> flags) throws Exception {
        String categoryFilter = flags.get("category");
        List<Expense> expenses = store.loadExpenses().stream()
                .filter(e -> categoryFilter == null || e.getCategory().equalsIgnoreCase(categoryFilter.trim()))
                .toList();

        System.out.printf("%-4s %-12s %-18s %-10s %s%n", "ID", "Date", "Description", "Amount", "Category");
        for (Expense e : expenses) {
            System.out.printf("%-4d %-12s %-18s $%-9s %s%n",
                    e.getId(), e.getDate(), e.getDescription(), formatAmount(e.getAmount()), e.getCategory());
        }
    }

    private static void handleSummary(Map<String, String> flags) throws Exception {
        List<Expense> expenses = store.loadExpenses();
        if (!flags.containsKey("month")) {
            BigDecimal total = sumAmounts(expenses);
            System.out.println("Total expenses: $" + formatAmount(total));
            return;
        }

        int month = parseMonth(flags.get("month"));
        int currentYear = LocalDate.now().getYear();
        List<Expense> monthly = expenses.stream()
                .filter(e -> e.getDate().getYear() == currentYear && e.getDate().getMonthValue() == month)
                .toList();

        String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        System.out.println("Total expenses for " + monthName + ": $" + formatAmount(sumAmounts(monthly)));
    }

    private static void handleBudget(Map<String, String> flags) throws Exception {
        int month = parseMonth(requireFlag(flags, "month"));
        BigDecimal limit = parsePositiveAmount(requireFlag(flags, "amount"));
        int year = LocalDate.now().getYear();

        Map<String, BigDecimal> budgets = store.loadBudgets();
        budgets.put(year + "-" + month, limit);
        store.saveBudgets(budgets);

        String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        System.out.println("Budget for " + monthName + " set to $" + formatAmount(limit));
    }

    private static void handleExport(Map<String, String> flags) throws Exception {
        Path output = Path.of(flags.getOrDefault("file", "expenses.csv"));
        List<Expense> expenses = store.loadExpenses();
        store.exportCsv(expenses, output);
        System.out.println("Exported " + expenses.size() + " expenses to " + output.toAbsolutePath());
    }

    private static void checkBudgetWarning(List<Expense> expenses, int year, int month) throws Exception {
        BigDecimal limit = store.loadBudgets().get(year + "-" + month);
        if (limit == null) {
            return;
        }
        BigDecimal spent = sumAmounts(expenses.stream()
                .filter(e -> e.getDate().getYear() == year && e.getDate().getMonthValue() == month)
                .toList());
        if (spent.compareTo(limit) > 0) {
            String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
            System.out.println("Warning: " + monthName + " spending ($" + formatAmount(spent)
                    + ") exceeds budget ($" + formatAmount(limit) + ")");
        }
    }

    private static Map<String, String> parseFlags(String[] args) {
        Map<String, String> flags = new HashMap<>();
        for (int i = 1; i < args.length; i++) {
            if (args[i].startsWith("--")) {
                String key = args[i].substring(2).toLowerCase(Locale.ROOT);
                if (i + 1 >= args.length || args[i + 1].startsWith("--")) {
                    throw new IllegalArgumentException("Missing value for --" + key);
                }
                flags.put(key, args[++i]);
            }
        }
        return flags;
    }

    private static String requireFlag(Map<String, String> flags, String key) {
        String value = flags.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required flag --" + key);
        }
        return value.trim();
    }

    private static BigDecimal parsePositiveAmount(String raw) {
        try {
            BigDecimal amount = new BigDecimal(raw.trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be greater than 0.");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid amount: " + raw);
        }
    }

    private static int parseId(String raw) {
        try {
            int id = Integer.parseInt(raw.trim());
            if (id <= 0) {
                throw new IllegalArgumentException("ID must be a positive number.");
            }
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid ID: " + raw);
        }
    }

    private static int parseMonth(String raw) {
        try {
            int month = Integer.parseInt(raw.trim());
            if (month < 1 || month > 12) {
                throw new IllegalArgumentException("Month must be between 1 and 12.");
            }
            return month;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid month: " + raw);
        }
    }

    private static BigDecimal sumAmounts(List<Expense> expenses) {
        BigDecimal total = BigDecimal.ZERO;
        for (Expense e : expenses) {
            total = total.add(e.getAmount());
        }
        return total;
    }

    private static String formatAmount(BigDecimal amount) {
        return amount.stripTrailingZeros().toPlainString();
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  java ExpenseTrackerApp add --description \"Lunch\" --amount 20 [--category \"Food\"]");
        System.out.println(
                "  java ExpenseTrackerApp update --id 1 [--description \"Text\"] [--amount 25] [--category \"Food\"]");
        System.out.println("  java ExpenseTrackerApp delete --id 1");
        System.out.println("  java ExpenseTrackerApp list [--category \"Food\"]");
        System.out.println("  java ExpenseTrackerApp summary [--month 12]");
        System.out.println("  java ExpenseTrackerApp budget --month 12 --amount 500");
        System.out.println("  java ExpenseTrackerApp export [--file expenses.csv]");
    }
}
