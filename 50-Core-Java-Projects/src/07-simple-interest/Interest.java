public class Interest {

    static double simple(double p, double rate, int years) {
        return p * rate * years / 100;
    }

    static double compound(double p, double rate, int years) {
        double amount = p * Math.pow(1 + rate / 100, years);
        return amount - p;                       // interest only, not the total
    }

    public static void main(String[] args) {
        double p = 100000;    // principal
        double rate = 8;      // percent per year
        int years = 5;

        double si = simple(p, rate, years);
        double ci = compound(p, rate, years);

        System.out.printf("Principal        : Rs %.2f%n", p);
        System.out.printf("Simple interest  : Rs %.2f%n", si);
        System.out.printf("Compound interest: Rs %.2f%n", ci);
        System.out.printf("Compounding earns you Rs %.2f more%n", ci - si);
    }
}
