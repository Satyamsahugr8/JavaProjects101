import java.util.function.*;

@FunctionalInterface
interface Transformer {
    String apply(String input);
}

public class FunctionalDemo {

    static String process(String input, Transformer t) { return t.apply(input); }

    public static void main(String[] args) {
        // Custom functional interface, supplied as a lambda.
        System.out.println(process("hello", s -> s.toUpperCase()));

        // Built-in functional interfaces.
        Function<Integer, Integer> doubler = x -> x * 2;
        Function<Integer, Integer> plusTen = x -> x + 10;
        System.out.println("double then +10: " + doubler.andThen(plusTen).apply(5));  // 20

        Predicate<String> isLong = s -> s.length() > 3;
        System.out.println("isLong('hi')   : " + isLong.test("hi"));

        Supplier<String> greeter = () -> "Hello from a Supplier";
        System.out.println(greeter.get());

        Consumer<String> printer = s -> System.out.println("Consumed: " + s);
        printer.accept("some data");
    }
}
