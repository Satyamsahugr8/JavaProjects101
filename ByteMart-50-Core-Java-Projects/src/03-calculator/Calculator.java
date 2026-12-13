public class Calculator {

    static double calculate(double a, double b, char op) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/':
                if (b == 0) {                       // the one edge case that matters
                    System.out.println("Error: cannot divide by zero");
                    return Double.NaN;
                }
                return a / b;
            default:
                System.out.println("Unknown operator: " + op);
                return Double.NaN;
        }
    }

    public static void main(String[] args) {
        System.out.println("12 + 8  = " + calculate(12, 8, '+'));
        System.out.println("12 - 8  = " + calculate(12, 8, '-'));
        System.out.println("12 * 8  = " + calculate(12, 8, '*'));
        System.out.println("12 / 8  = " + calculate(12, 8, '/'));
        System.out.println("12 / 0  = " + calculate(12, 0, '/'));
    }
}
