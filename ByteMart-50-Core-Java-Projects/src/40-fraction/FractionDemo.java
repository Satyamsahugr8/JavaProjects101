class Fraction {
    private final int num, den;

    Fraction(int num, int den) {
        if (den == 0) throw new ArithmeticException("denominator is zero");
        if (den < 0) { num = -num; den = -den; }   // keep the sign on top
        int g = gcd(Math.abs(num), den);
        this.num = num / g;                          // store fully reduced
        this.den = den / g;
    }

    private static int gcd(int a, int b) { return b == 0 ? Math.max(a, 1) : gcd(b, a % b); }

    Fraction add(Fraction o)      { return new Fraction(num * o.den + o.num * den, den * o.den); }
    Fraction multiply(Fraction o) { return new Fraction(num * o.num, den * o.den); }

    @Override public String toString() { return den == 1 ? "" + num : num + "/" + den; }
}

public class FractionDemo {
    public static void main(String[] args) {
        Fraction a = new Fraction(1, 2);
        Fraction b = new Fraction(1, 3);
        System.out.println("1/2 + 1/3 = " + a.add(b));        // 5/6
        System.out.println("1/2 * 1/3 = " + a.multiply(b));   // 1/6
        System.out.println("2/4 reduces to " + new Fraction(2, 4));  // 1/2
    }
}
