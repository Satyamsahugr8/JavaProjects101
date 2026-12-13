public class GradeCalculator {

    static char grade(double mark) {
        if (mark >= 90) return 'A';
        if (mark >= 75) return 'B';
        if (mark >= 60) return 'C';
        if (mark >= 40) return 'D';
        return 'F';
    }

    public static void main(String[] args) {
        double[] marks = {92, 68, 74, 55, 88};
        double total = 0;

        for (double m : marks) {
            System.out.printf("Mark %.0f -> grade %c%n", m, grade(m));
            total += m;
        }

        double average = total / marks.length;
        System.out.printf("Average: %.1f -> grade %c%n", average, grade(average));
    }
}
