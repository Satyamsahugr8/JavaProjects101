public class BMICalculator {

    static double bmi(double weightKg, double heightM) {
        return weightKg / (heightM * heightM);
    }

    static String category(double bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25.0) return "Normal";
        if (bmi < 30.0) return "Overweight";
        return "Obese";
    }

    public static void main(String[] args) {
        double[][] people = {{70, 1.75}, {55, 1.60}, {95, 1.70}};
        for (double[] person : people) {
            double b = bmi(person[0], person[1]);
            System.out.printf("%.0f kg, %.2f m -> BMI %.1f (%s)%n",
                    person[0], person[1], b, category(b));
        }
    }
}
