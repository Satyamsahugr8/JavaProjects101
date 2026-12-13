import java.util.*;
import java.util.function.*;

public class LambdaStrategy {

    private final Map<String, DoubleBinaryOperator> ops = new HashMap<>();

    LambdaStrategy() {
        ops.put("+", (a, b) -> a + b);
        ops.put("-", (a, b) -> a - b);
        ops.put("*", (a, b) -> a * b);
        ops.put("/", (a, b) -> b == 0 ? Double.NaN : a / b);
        ops.put("^", Math::pow);            // a method reference works too
    }

    double calc(double a, String op, double b) {
        DoubleBinaryOperator f = ops.get(op);
        if (f == null) throw new IllegalArgumentException("unknown op: " + op);
        return f.applyAsDouble(a, b);
    }

    public static void main(String[] args) {
        LambdaStrategy calc = new LambdaStrategy();
        System.out.println("5 + 3 = " + calc.calc(5, "+", 3));
        System.out.println("5 ^ 3 = " + calc.calc(5, "^", 3));
        System.out.println("5 / 0 = " + calc.calc(5, "/", 0));
    }
}
