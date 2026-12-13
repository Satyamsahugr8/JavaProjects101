import java.util.Arrays;

class Student {
    private final String name;
    private final int roll;
    private final int[] marks;

    Student(String name, int roll, int[] marks) {
        this.name = name;
        this.roll = roll;
        this.marks = marks;
    }

    double percentage() {
        int sum = 0;
        for (int m : marks) sum += m;
        return (double) sum / marks.length;
    }

    char grade() {
        double p = percentage();
        return p >= 90 ? 'A' : p >= 75 ? 'B' : p >= 60 ? 'C' : p >= 40 ? 'D' : 'F';
    }

    @Override
    public String toString() {
        return String.format("#%d %-8s marks=%s  %.1f%% (%c)",
                roll, name, Arrays.toString(marks), percentage(), grade());
    }
}

public class StudentDemo {
    public static void main(String[] args) {
        Student[] students = {
            new Student("Aditi", 1, new int[]{92, 88, 95}),
            new Student("Karan", 2, new int[]{55, 62, 48}),
        };
        for (Student s : students) System.out.println(s);
    }
}
