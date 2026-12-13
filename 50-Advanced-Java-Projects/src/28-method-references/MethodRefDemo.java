import java.util.*;
import java.util.function.*;
import java.util.stream.*;

public class MethodRefDemo {
    public static void main(String[] args) {
        // 1. Static method reference.
        Function<String, Integer> parse = Integer::parseInt;
        System.out.println("parse('42') + 8 = " + (parse.apply("42") + 8));

        // 2. Reference to an instance method of a particular object.
        String prefix = "ByteMart";
        Predicate<String> startsWithIt = prefix::startsWith;
        System.out.println("prefix.startsWith('Byte')? " + startsWithIt.test("Byte"));

        // 3. Reference to an instance method of an arbitrary object of a type.
        List<String> words = new ArrayList<>(List.of("banana", "Apple", "cherry"));
        words.sort(String::compareToIgnoreCase);
        System.out.println("Sorted: " + words);

        // 4. Constructor reference.
        Supplier<ArrayList<String>> maker = ArrayList::new;
        List<String> fresh = maker.get();
        fresh.add("made via ClassName::new");
        System.out.println(fresh);

        System.out.println("Upper: " +
            words.stream().map(String::toUpperCase).collect(Collectors.toList()));
    }
}
