public class PrimeChecker {

    static boolean isPrime(int n) {
        if (n < 2) return false;
        // Only test up to the square root: a factor above it pairs with one below it.
        for (int i = 2; (long) i * i <= n; i++) {
            if (n % i == 0) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        System.out.println("Is 29 prime? " + isPrime(29));
        System.out.println("Is 30 prime? " + isPrime(30));

        System.out.print("Primes under 50: ");
        for (int i = 2; i < 50; i++) {
            if (isPrime(i)) System.out.print(i + " ");
        }
        System.out.println();
    }
}
