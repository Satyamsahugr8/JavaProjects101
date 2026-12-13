class Complex {
    private final double re, im;

    Complex(double re, double im) { this.re = re; this.im = im; }

    Complex add(Complex o) { return new Complex(re + o.re, im + o.im); }

    Complex multiply(Complex o) {
        // (a+bi)(c+di) = (ac - bd) + (ad + bc)i
        return new Complex(re * o.re - im * o.im, re * o.im + im * o.re);
    }

    double magnitude() { return Math.hypot(re, im); }

    @Override
    public String toString() {
        return String.format("%.1f %s %.1fi", re, im < 0 ? "-" : "+", Math.abs(im));
    }
}

public class ComplexDemo {
    public static void main(String[] args) {
        Complex a = new Complex(3, 4);
        Complex b = new Complex(1, -2);
        System.out.println("a       = " + a);
        System.out.println("b       = " + b);
        System.out.println("a + b   = " + a.add(b));
        System.out.println("a * b   = " + a.multiply(b));
        System.out.printf ("|a|     = %.2f%n", a.magnitude());
    }
}
