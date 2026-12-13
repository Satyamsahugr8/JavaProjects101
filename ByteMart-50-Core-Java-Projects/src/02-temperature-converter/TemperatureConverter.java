public class TemperatureConverter {

    static double celsiusToFahrenheit(double c) { return c * 9 / 5 + 32; }
    static double celsiusToKelvin(double c)     { return c + 273.15; }
    static double fahrenheitToCelsius(double f) { return (f - 32) * 5 / 9; }

    public static void main(String[] args) {
        double c = 37.0;
        System.out.printf("%.1f C = %.1f F%n", c, celsiusToFahrenheit(c));
        System.out.printf("%.1f C = %.1f K%n", c, celsiusToKelvin(c));

        double f = 98.6;
        System.out.printf("%.1f F = %.1f C%n", f, fahrenheitToCelsius(f));
    }
}
