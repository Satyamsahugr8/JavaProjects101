import java.util.*;
import java.util.stream.*;

public class StatsDemo {
    public static void main(String[] args) {
        int[] scores = {88, 92, 75, 63, 99, 84, 71, 92, 88, 55};

        IntSummaryStatistics stats = IntStream.of(scores).summaryStatistics();
        System.out.printf("count=%d min=%d max=%d avg=%.1f%n",
            stats.getCount(), stats.getMin(), stats.getMax(), stats.getAverage());

        String text = "red blue red green blue red green red blue yellow";
        Map<String, Long> freq = Arrays.stream(text.split(" "))
            .collect(Collectors.groupingBy(w -> w, Collectors.counting()));

        System.out.println("Word frequency, most common first:");
        freq.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(3)
            .forEach(e -> System.out.printf("  %-8s %d%n", e.getKey(), e.getValue()));

        double passRate = IntStream.of(scores).filter(s -> s >= 70).count() * 100.0 / scores.length;
        System.out.printf("Pass rate (>=70): %.0f%%%n", passRate);
    }
}
