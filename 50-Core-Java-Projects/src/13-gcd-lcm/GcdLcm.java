public class GcdLcm {

    static long gcd(long a, long b) {
        while (b != 0) {
            long t = b;
            b = a % b;      // Euclid's step
            a = t;
        }
        return a;
    }

    static long lcm(long a, long b) {
        return a / gcd(a, b) * b;   // divide first — keeps the numbers small
    }

    public static void main(String[] args) {
        long a = 48, b = 60;
        System.out.println("gcd(" + a + ", " + b + ") = " + gcd(a, b));
        System.out.println("lcm(" + a + ", " + b + ") = " + lcm(a, b));
    }
}
