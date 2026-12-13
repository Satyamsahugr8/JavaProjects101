import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class WordCounterFile {
    public static void main(String[] args) throws IOException {
        Path file = Path.of("essay.txt");
        Files.write(file, List.of(
            "Java is simple. Java is powerful.",
            "Learning Java is a good investment.",
            "Java runs everywhere Java is installed."
        ));

        List<String> lines = Files.readAllLines(file);
        Map<String, Integer> freq = new HashMap<>();
        int words = 0;

        for (String line : lines) {
            for (String w : line.toLowerCase().split("\\W+")) {
                if (w.isEmpty()) continue;
                freq.put(w, freq.getOrDefault(w, 0) + 1);
                words++;
            }
        }

        System.out.println("Lines: " + lines.size() + ", words: " + words);
        System.out.println("Top 3 words:");
        freq.entrySet().stream()
            .sorted((a, b) -> b.getValue() - a.getValue())
            .limit(3)
            .forEach(e -> System.out.printf("  %-8s %d%n", e.getKey(), e.getValue()));

        Files.deleteIfExists(file);
    }
}
