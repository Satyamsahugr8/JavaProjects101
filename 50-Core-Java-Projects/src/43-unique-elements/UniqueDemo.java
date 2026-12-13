import java.util.*;

public class UniqueDemo {
    public static void main(String[] args) {
        List<Integer> nums = List.of(3, 1, 4, 1, 5, 9, 2, 6, 5, 3, 5);

        Set<Integer> unique = new LinkedHashSet<>(nums);   // keeps first-seen order
        System.out.println("Unique (in order): " + unique);

        List<String> a = List.of("apple", "banana", "cherry");
        List<String> b = List.of("banana", "cherry", "date");

        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);                          // keep only shared
        System.out.println("In both: " + intersection);

        Set<String> onlyInA = new HashSet<>(a);
        onlyInA.removeAll(b);                               // drop shared
        System.out.println("Only in A: " + onlyInA);
    }
}
