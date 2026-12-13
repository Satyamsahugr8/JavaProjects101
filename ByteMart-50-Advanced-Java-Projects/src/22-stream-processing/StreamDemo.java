import java.util.*;
import java.util.stream.*;

public class StreamDemo {
    public static void main(String[] args) {
        List<Integer> nums = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        int sumOfEvenSquares = nums.stream()
            .filter(n -> n % 2 == 0)      // keep evens
            .map(n -> n * n)              // square them
            .reduce(0, Integer::sum);     // add them up
        System.out.println("Sum of even squares: " + sumOfEvenSquares);

        List<String> names = List.of("aditi", "karan", "meghali", "rahul");
        String joined = names.stream()
            .filter(s -> s.length() > 4)
            .map(String::toUpperCase)
            .collect(Collectors.joining(", "));
        System.out.println("Long names: " + joined);

        System.out.println("Average of all: " +
            nums.stream().mapToInt(Integer::intValue).average().orElse(0));
    }
}
