import java.util.*;

public class ExpressionEvaluator {

    static int precedence(char op) { return (op == '+' || op == '-') ? 1 : 2; }

    static int apply(int b, int a, char op) {
        return switch (op) {
            case '+' -> a + b; case '-' -> a - b;
            case '*' -> a * b; default -> a / b;
        };
    }

    static int evaluate(String expr) {
        Deque<Integer> nums = new ArrayDeque<>();
        Deque<Character> ops = new ArrayDeque<>();
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (c == ' ') { i++; }
            else if (Character.isDigit(c)) {
                int n = 0;
                while (i < expr.length() && Character.isDigit(expr.charAt(i)))
                    n = n * 10 + (expr.charAt(i++) - '0');
                nums.push(n);
            } else if (c == '(') { ops.push(c); i++; }
            else if (c == ')') {
                while (ops.peek() != '(') nums.push(apply(nums.pop(), nums.pop(), ops.pop()));
                ops.pop(); i++;
            } else {   // an operator
                while (!ops.isEmpty() && ops.peek() != '(' && precedence(ops.peek()) >= precedence(c))
                    nums.push(apply(nums.pop(), nums.pop(), ops.pop()));
                ops.push(c); i++;
            }
        }
        while (!ops.isEmpty()) nums.push(apply(nums.pop(), nums.pop(), ops.pop()));
        return nums.pop();
    }

    public static void main(String[] args) {
        String[] tests = {"3 + 4 * 2", "(3 + 4) * 2", "10 + 2 * 6", "100 * 2 + 12", "100 * ( 2 + 12 ) / 14"};
        for (String e : tests) System.out.printf("%-24s = %d%n", e, evaluate(e));
    }
}
