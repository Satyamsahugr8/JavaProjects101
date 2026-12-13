public class SeriesSum {

    static double approximateE(int terms) {
        double sum = 1, factorial = 1;
        for (int k = 1; k < terms; k++) {
            factorial *= k;             // roll the factorial forward
            sum += 1.0 / factorial;
        }
        return sum;
    }

    static double approximatePi(int terms) {
        double sum = 0;
        for (int k = 0; k < terms; k++) {
            sum += Math.pow(-1, k) / (2 * k + 1);   // Leibniz series
        }
        return sum * 4;
    }

    public static void main(String[] args) {
        int n = 100;
        long naturalSum = (long) n * (n + 1) / 2;
        System.out.println("Sum 1.." + n + " = " + naturalSum);
        System.out.printf("e  approx = %.6f (actual %.6f)%n", approximateE(20), Math.E);
        System.out.printf("pi approx = %.6f (actual %.6f)%n", approximatePi(100000), Math.PI);
    }
}
