import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * The academic rules: who may enrol in what, what counts as a valid mark,
 * and how a weighted GPA is worked out.
 */
public class CollegeService {

    private final StudentDao students = new StudentDao();
    private final CourseDao courses = new CourseDao();
    private final EnrollmentDao enrollments = new EnrollmentDao();

    public static class RuleException extends Exception {
        public RuleException(String message) { super(message); }
    }

    // --- students ---------------------------------------------------------

    public List<Student> allStudents() throws SQLException { return students.findAll(); }

    public List<Student> searchStudents(String term) throws SQLException {
        return (term == null || term.isBlank()) ? students.findAll() : students.search(term);
    }

    public void admit(Student s) throws SQLException, RuleException {
        validate(s);
        try {
            students.insert(s);
        } catch (SQLException e) {
            throw new RuleException("Roll number " + s.rollNo() + " is already on the roll.");
        }
    }

    public void updateStudent(Student s) throws SQLException, RuleException {
        validate(s);
        students.update(s);
    }

    public void removeStudent(int id) throws SQLException { students.delete(id); }

    private void validate(Student s) throws RuleException {
        if (s.rollNo() == null || s.rollNo().isBlank())
            throw new RuleException("A student needs a roll number.");
        if (s.name() == null || s.name().isBlank())
            throw new RuleException("A student needs a name.");
    }

    /**
     * Admission and the first term's enrolments, written as one unit of work:
     * if any course fails, the student row is rolled back too.
     */
    public int admitWithCourses(Student s, List<Integer> courseIds)
            throws SQLException, RuleException {
        validate(s);
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try {
                int studentId = students.insert(c, s);
                for (int courseId : courseIds) enrollments.insert(c, studentId, courseId);
                c.commit();
                return studentId;
            } catch (SQLException e) {
                c.rollback();
                throw new RuleException("Admission rolled back: " + e.getMessage());
            }
        }
    }

    // --- courses ----------------------------------------------------------

    public List<Course> allCourses() throws SQLException { return courses.findAll(); }

    public void addCourse(Course c) throws SQLException, RuleException {
        validate(c);
        try {
            courses.insert(c);
        } catch (SQLException e) {
            throw new RuleException("Course code " + c.code() + " already exists.");
        }
    }

    public void updateCourse(Course c) throws SQLException, RuleException {
        validate(c);
        courses.update(c);
    }

    public void removeCourse(int id) throws SQLException, RuleException {
        if (!courses.delete(id))
            throw new RuleException("Students are enrolled in this course, so it cannot be removed.");
    }

    private void validate(Course c) throws RuleException {
        if (c.code() == null || c.code().isBlank())
            throw new RuleException("A course needs a code.");
        if (c.title() == null || c.title().isBlank())
            throw new RuleException("A course needs a title.");
        if (c.credits() <= 0) throw new RuleException("Credits must be at least one.");
    }

    // --- enrolments and marks ---------------------------------------------

    public List<Enrollment> allEnrollments() throws SQLException { return enrollments.findAll(); }

    public List<Enrollment> reportCard(int studentId) throws SQLException {
        return enrollments.findByStudent(studentId);
    }

    public void enroll(int studentId, int courseId) throws SQLException, RuleException {
        if (enrollments.exists(studentId, courseId))
            throw new RuleException("That student is already enrolled in this course.");
        enrollments.insert(studentId, courseId);
    }

    /** Marks are checked here, and the grade is derived rather than typed in. */
    public String recordMarks(int enrollmentId, int marks) throws SQLException, RuleException {
        if (marks < 0 || marks > 100)
            throw new RuleException("Marks must be between 0 and 100.");
        String grade = Enrollment.gradeFor(marks);
        enrollments.recordMarks(enrollmentId, marks, grade);
        return grade;
    }

    public void unenroll(int enrollmentId) throws SQLException { enrollments.delete(enrollmentId); }

    /**
     * A credit-weighted GPA: a four-credit subject moves the number twice as much
     * as a two-credit one. Unmarked papers are left out entirely.
     */
    public double gpaOf(int studentId) throws SQLException {
        double points = 0;
        int credits = 0;
        for (Enrollment e : enrollments.findByStudent(studentId)) {
            if (!e.isGraded()) continue;
            points += Enrollment.pointsFor(e.grade()) * e.credits();
            credits += e.credits();
        }
        return credits == 0 ? 0 : points / credits;
    }

    // --- reports ----------------------------------------------------------

    public int studentCount() throws SQLException { return students.count(); }

    public int courseCount() throws SQLException { return courses.count(); }

    public int pendingMarks() throws SQLException { return enrollments.pendingMarksCount(); }

    public Map<String, Double> classRanking() throws SQLException { return enrollments.ranking(); }

    public Map<String, Double> subjectAverages() throws SQLException {
        return courses.averageMarksByCourse();
    }

    public Map<String, Integer> gradeSpread() throws SQLException {
        return enrollments.gradeDistribution();
    }
}
