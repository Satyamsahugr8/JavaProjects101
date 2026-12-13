public class Factorial {

    static long iterative(int n) {
        long result = 1;
        for (int i = 2; i <= n; i++) result *= i;
        return result;
    }

    static long recursive(int n) {
        if (n <= 1) return 1;            // base case — without this it never stops
        return n * recursive(n - 1);
    }

    public static void main(String[] args) {
        for (int n = 0; n <= 15; n += 5) {
            System.out.printf("%2d! = %d (loop) / %d (recursion)%n",
                    n, iterative(n), recursive(n));
        }
    }
}
