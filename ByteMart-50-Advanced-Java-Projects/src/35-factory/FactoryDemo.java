interface Shape { double area(); }

class Circle implements Shape {
    private final double r;
    Circle(double r) { this.r = r; }
    public double area() { return Math.PI * r * r; }
}

class Square implements Shape {
    private final double s;
    Square(double s) { this.s = s; }
    public double area() { return s * s; }
}

class ShapeFactory {
    static Shape create(String type, double size) {
        return switch (type.toLowerCase()) {
            case "circle" -> new Circle(size);
            case "square" -> new Square(size);
            default -> throw new IllegalArgumentException("unknown shape: " + type);
        };
    }
}

public class FactoryDemo {
    public static void main(String[] args) {
        String[] types = {"circle", "square"};
        for (String t : types) {
            Shape shape = ShapeFactory.create(t, 4);       // caller never says 'new Circle'
            System.out.printf("%-8s area = %.2f%n", t, shape.area());
        }
    }
}
