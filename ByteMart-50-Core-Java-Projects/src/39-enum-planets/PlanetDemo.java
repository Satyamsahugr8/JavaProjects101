enum Planet {
    MERCURY(3.303e+23, 2.4397e6),
    EARTH  (5.976e+24, 6.37814e6),
    JUPITER(1.9e+27,   7.1492e7);

    private final double mass, radius;
    private static final double G = 6.67300E-11;

    Planet(double mass, double radius) {   // enum constructor
        this.mass = mass;
        this.radius = radius;
    }

    double surfaceGravity() { return G * mass / (radius * radius); }
    double weightOf(double massKg) { return massKg * surfaceGravity(); }
}

public class PlanetDemo {
    public static void main(String[] args) {
        double earthWeight = 75;                    // your weight on Earth, in "kg-force"
        double mass = earthWeight / Planet.EARTH.surfaceGravity();
        for (Planet p : Planet.values()) {          // iterate every constant
            System.out.printf("Weight on %-8s: %.1f%n", p, p.weightOf(mass));
        }
    }
}
