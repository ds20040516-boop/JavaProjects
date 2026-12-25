import java.math.BigDecimal;
import java.time.LocalDate;

public class Expense {
    private final int id;
    private final LocalDate date;
    private String description;
    private BigDecimal amount;
    private String category;

    public Expense(int id, LocalDate date, String description, BigDecimal amount, String category) {
        this.id = id;
        this.date = date;
        this.description = description;
        this.amount = amount;
        this.category = (category == null || category.isBlank()) ? "General" : category.trim();
    }

    public int getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setCategory(String category) {
        this.category = (category == null || category.isBlank()) ? "General" : category;
    }

    public String toJsonLine() {
        return "  {\"id\":" + id
                + ",\"date\":\"" + date
                + "\",\"description\":\"" + escapeJson(description)
                + "\",\"amount\":\"" + amount.stripTrailingZeros().toPlainString()
                + "\",\"category\":\"" + escapeJson(category) + "\"}";
    }

    public String toCsvLine() {
        return id + "," +
                date + "," +
                escapeCsv(description) + "," +
                amount.stripTrailingZeros().toPlainString() + "," +
                escapeCsv(category);
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}