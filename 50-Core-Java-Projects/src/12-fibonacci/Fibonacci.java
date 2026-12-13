import java.util.Arrays;

public class Fibonacci {

    static long[] series(int count) {
        long[] fib = new long[count];
        for (int i = 0; i < count; i++) {
            fib[i] = (i < 2) ? i : fib[i - 1] + fib[i - 2];
        }
        return fib;
    }

    public static void main(String[] args) {
        System.out.println("First 15 Fibonacci numbers:");
        System.out.println(Arrays.toString(series(15)));
    }
}
