/**
 * A student sitting a course. Marks stay null until the paper is marked;
 * the grade is derived from the marks and stored alongside them.
 */
public record Enrollment(int id, int studentId, int courseId, Integer marks, String grade,
                         String rollNo, String studentName, String courseCode,
                         String courseTitle, int credits) {

    /** The college's marking scale, in one place. */
    public static String gradeFor(int marks) {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C";
        if (marks >= 50) return "D";
        return "F";
    }

    /** Grade points on a ten-point scale, used for the weighted GPA. */
    public static double pointsFor(String grade) {
        if (grade == null) return 0;
        return switch (grade) {
            case "A+" -> 10;
            case "A" -> 9;
            case "B" -> 8;
            case "C" -> 7;
            case "D" -> 6;
            default -> 0;
        };
    }

    public boolean isGraded() {
        return marks != null && grade != null;
    }
}
