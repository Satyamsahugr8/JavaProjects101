import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ExpenseTracker {

    record Expense(LocalDate date, String category, double amount, String note) {
        String toCsv() { return date + "," + category + "," + amount + "," + note; }
        static Expense fromCsv(String line) {
            String[] p = line.split(",", 4);
            return new Expense(LocalDate.parse(p[0]), p[1], Double.parseDouble(p[2]), p[3]);
        }
    }

    private final List<Expense> expenses = new ArrayList<>();

    void add(LocalDate date, String category, double amount, String note) {
        expenses.add(new Expense(date, category, amount, note));
    }

    void save(Path file) throws Exception {
        List<String> lines = expenses.stream().map(Expense::toCsv).collect(Collectors.toList());
        Files.write(file, lines);
    }

    void load(Path file) throws Exception {
        expenses.clear();
        for (String line : Files.readAllLines(file)) expenses.add(Expense.fromCsv(line));
    }

    double total() { return expenses.stream().mapToDouble(Expense::amount).sum(); }

    Map<String, Double> byCategory() {
        return expenses.stream().collect(Collectors.groupingBy(
                Expense::category, Collectors.summingDouble(Expense::amount)));
    }

    public static void main(String[] args) throws Exception {
        ExpenseTracker tracker = new ExpenseTracker();
        tracker.add(LocalDate.of(2026, 7, 1), "Groceries", 2450, "Weekly shop");
        tracker.add(LocalDate.of(2026, 7, 3), "Transport", 380, "Metro card");
        tracker.add(LocalDate.of(2026, 7, 5), "Groceries", 1120, "Vegetables");
        tracker.add(LocalDate.of(2026, 7, 8), "Dining", 1650, "Dinner out");
        tracker.add(LocalDate.of(2026, 7, 12), "Transport", 220, "Auto");

        Path file = Path.of("expenses.csv");
        tracker.save(file);
        System.out.println("Saved " + Files.readAllLines(file).size() + " expenses to " + file);

        ExpenseTracker reloaded = new ExpenseTracker();
        reloaded.load(file);

        System.out.printf("%nTotal this month: Rs %.2f%n", reloaded.total());
        System.out.println("By category:");
        reloaded.byCategory().entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> System.out.printf("   %-12s Rs %.2f%n", e.getKey(), e.getValue()));

        double budget = 5000;
        double total = reloaded.total();
        System.out.printf("%nBudget: Rs %.2f  ->  %s (Rs %.2f %s)%n",
                budget,
                total > budget ? "OVER BUDGET" : "within budget",
                Math.abs(budget - total),
                total > budget ? "over" : "left");

        Files.deleteIfExists(file);
    }
}
