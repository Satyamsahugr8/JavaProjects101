import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class FileDemo {
    public static void main(String[] args) throws IOException {
        Path file = Path.of("notes.txt");

        // Write three lines.
        Files.write(file, List.of("First line", "Second line", "Third line"));

        // Append one more.
        Files.write(file, List.of("Appended line"), StandardOpenOption.APPEND);

        // Read it all back.
        List<String> lines = Files.readAllLines(file);
        System.out.println("File has " + lines.size() + " lines:");
        lines.forEach(l -> System.out.println("  " + l));

        Files.deleteIfExists(file);   // tidy up the demo
    }
}
