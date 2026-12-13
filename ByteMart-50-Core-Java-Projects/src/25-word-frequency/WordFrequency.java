import java.util.*;

public class WordFrequency {
    public static void main(String[] args) {
        String text = "the quick brown fox the lazy dog the fox jumps the dog";
        Map<String, Integer> counts = new HashMap<>();

        for (String word : text.toLowerCase().split("\\W+")) {
            if (word.isEmpty()) continue;
            counts.put(word, counts.getOrDefault(word, 0) + 1);
        }

        counts.entrySet().stream()
              .sorted((a, b) -> b.getValue() - a.getValue())   // most frequent first
              .forEach(e -> System.out.printf("%-8s %d%n", e.getKey(), e.getValue()));
    }
}
