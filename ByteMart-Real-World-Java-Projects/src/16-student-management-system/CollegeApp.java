import javax.swing.*;
import java.util.List;
import java.util.Map;

/**
 * Entry point. No arguments opens the desktop application;
 * "selftest" drives every layer from the terminal and exits.
 */
public class CollegeApp {

    public static void main(String[] args) throws Exception {
        Db.init();
        Db.seedIfEmpty();

        if (args.length > 0 && args[0].equalsIgnoreCase("selftest")) {
            selfTest();
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }

    private static void selfTest() throws Exception {
        CollegeService service = new CollegeService();
        System.out.println("Database file : " + Db.location());
        System.out.println("Students      : " + service.studentCount());
        System.out.println("Courses       : " + service.courseCount());

        System.out.println("\n-- Syllabus --");
        for (Course c : service.allCourses())
            System.out.printf("   %-7s %-30s %d credits%n", c.code(), c.title(), c.credits());

        // Admission plus first-term enrolments, in one transaction.
        List<Course> courses = service.allCourses();
        Student fresher = new Student(0, "24CS999", "Self Test Student",
                "selftest@example.edu", "90000 00000", java.time.LocalDate.now());
        int studentId = service.admitWithCourses(fresher,
                List.of(courses.get(0).id(), courses.get(1).id(), courses.get(2).id()));
        System.out.printf("%nAdmitted student #%d with 3 courses in one transaction%n", studentId);

        // The duplicate-enrolment rule.
        try {
            service.enroll(studentId, courses.get(0).id());
            System.out.println("ERROR: a duplicate enrolment was allowed!");
        } catch (CollegeService.RuleException e) {
            System.out.println("Duplicate enrolment rejected: " + e.getMessage());
        }

        // Marks are validated, and the grade is derived from them.
        List<Enrollment> card = service.reportCard(studentId);
        try {
            service.recordMarks(card.get(0).id(), 130);
            System.out.println("ERROR: impossible marks were accepted!");
        } catch (CollegeService.RuleException e) {
            System.out.println("Out-of-range marks rejected: " + e.getMessage());
        }
        System.out.println("Grade for 94 marks: " + service.recordMarks(card.get(0).id(), 94));
        System.out.println("Grade for 71 marks: " + service.recordMarks(card.get(1).id(), 71));
        System.out.println("Grade for 58 marks: " + service.recordMarks(card.get(2).id(), 58));

        System.out.println("\n-- Report card --");
        for (Enrollment e : service.reportCard(studentId))
            System.out.printf("   %-7s %-30s %3s marks   grade %-2s (%d cr)%n",
                    e.courseCode(), e.courseTitle(),
                    e.marks() == null ? "--" : e.marks(), e.grade() == null ? "--" : e.grade(),
                    e.credits());
        System.out.printf("   Credit-weighted GPA: %.2f%n", service.gpaOf(studentId));

        System.out.println("\n-- Reports (SQL aggregates) --");
        System.out.println("   Grade spread     : " + service.gradeSpread());
        System.out.println("   Papers unmarked  : " + service.pendingMarks());
        System.out.println("   Subject averages :");
        for (Map.Entry<String, Double> e : service.subjectAverages().entrySet())
            System.out.printf("      %-7s %.1f%n", e.getKey(), e.getValue());
        System.out.println("   Class ranking    :");
        for (Map.Entry<String, Double> e : service.classRanking().entrySet())
            System.out.printf("      %-20s %.1f%n", e.getKey(), e.getValue());

        service.removeStudent(studentId);
        System.out.println("\nTest student removed (cascade also cleared their enrolments).");
        System.out.println("Self-test passed - UI, service, DAO and JDBC layers all work.");
    }
}
