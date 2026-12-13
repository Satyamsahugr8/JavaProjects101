import java.util.*;

public class BracketChecker {

    static boolean isBalanced(String s) {
        Deque<Character> stack = new ArrayDeque<>();
        Map<Character, Character> pairs = Map.of(')', '(', ']', '[', '}', '{');

        for (char c : s.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') {
                stack.push(c);
            } else if (pairs.containsKey(c)) {
                if (stack.isEmpty() || stack.pop() != pairs.get(c)) return false;
            }
        }
        return stack.isEmpty();          // nothing left open
    }

    public static void main(String[] args) {
        String[] tests = {"(a[b]{c})", "([)]", "(((", "a + b) * c", "{[()]}"};
        for (String t : tests) {
            System.out.printf("%-12s -> %s%n", t, isBalanced(t) ? "balanced" : "NOT balanced");
        }
    }
}
