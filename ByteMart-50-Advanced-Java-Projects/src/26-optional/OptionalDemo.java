import java.util.*;

public class OptionalDemo {

    static Optional<String> findUser(int id) {
        Map<Integer, String> users = Map.of(1, "Aditi", 2, "Karan");
        return Optional.ofNullable(users.get(id));
    }

    public static void main(String[] args) {
        // Present: transform and use.
        String name = findUser(1)
            .map(String::toUpperCase)
            .orElse("UNKNOWN");
        System.out.println("User 1: " + name);

        // Absent: fall back cleanly, no NullPointerException.
        System.out.println("User 9: " + findUser(9).orElse("UNKNOWN"));

        // Run code only if present.
        findUser(2).ifPresent(u -> System.out.println("Found and greeting " + u));

        // Chained length, with a default.
        int len = findUser(9).map(String::length).orElse(0);
        System.out.println("User 9 name length: " + len);
    }
}
