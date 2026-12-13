import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;

/** Owns the database: connection settings, the schema, and the opening roll. */
public final class Db {

    private static final String URL = "jdbc:h2:./data/college;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private Db() { }

    public static Connection connect() throws SQLException {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (Exception e) {
            throw new SQLException("Could not create the data folder", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String location() {
        return Path.of("data", "college.mv.db").toAbsolutePath().toString();
    }

    public static void init() throws SQLException {
        String course =
            "CREATE TABLE IF NOT EXISTS course (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  code VARCHAR(12) NOT NULL UNIQUE," +
            "  title VARCHAR(80) NOT NULL," +
            "  credits INT NOT NULL" +
            ")";

        String student =
            "CREATE TABLE IF NOT EXISTS student (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  roll_no VARCHAR(16) NOT NULL UNIQUE," +
            "  name VARCHAR(80) NOT NULL," +
            "  email VARCHAR(80)," +
            "  phone VARCHAR(20)," +
            "  admitted_on DATE NOT NULL" +
            ")";

        // One row per student per course - the UNIQUE constraint makes a
        // duplicate enrolment impossible even if the checks above it are skipped.
        String enrollment =
            "CREATE TABLE IF NOT EXISTS enrollment (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  student_id INT NOT NULL," +
            "  course_id INT NOT NULL," +
            "  marks INT," +
            "  grade VARCHAR(2)," +
            "  CONSTRAINT uq_enrolment UNIQUE (student_id, course_id)," +
            "  CONSTRAINT fk_enrol_student FOREIGN KEY (student_id)" +
            "      REFERENCES student(id) ON DELETE CASCADE," +
            "  CONSTRAINT fk_enrol_course FOREIGN KEY (course_id) REFERENCES course(id)" +
            ")";

        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute(course);
            s.execute(student);
            s.execute(enrollment);
        }
    }

    /** Fills a brand-new database with a syllabus, a class and some results. */
    public static void seedIfEmpty() throws SQLException {
        try (Connection c = connect()) {
            if (count(c, "course") > 0) return;

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO course(code, title, credits) VALUES (?,?,?)")) {
                addCourse(ps, "CS101", "Programming Fundamentals", 4);
                addCourse(ps, "CS201", "Data Structures", 4);
                addCourse(ps, "CS210", "Database Systems", 3);
                addCourse(ps, "MA101", "Discrete Mathematics", 3);
                addCourse(ps, "EN105", "Technical Communication", 2);
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO student(roll_no, name, email, phone, admitted_on)" +
                    " VALUES (?,?,?,?,?)")) {
                addStudent(ps, "24CS001", "Aditya Menon", "aditya.m@example.edu", "97400 61001");
                addStudent(ps, "24CS002", "Ishita Ghosh", "ishita.g@example.edu", "97400 61002");
                addStudent(ps, "24CS003", "Rohan Patil", "rohan.p@example.edu", "97400 61003");
                addStudent(ps, "24CS004", "Zoya Ansari", "zoya.a@example.edu", "97400 61004");
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO enrollment(student_id, course_id, marks, grade) VALUES (?,?,?,?)")) {
                addEnrollment(ps, 1, 1, 92, "A+");
                addEnrollment(ps, 1, 2, 84, "A");
                addEnrollment(ps, 1, 3, 78, "B");
                addEnrollment(ps, 2, 1, 88, "A");
                addEnrollment(ps, 2, 2, 91, "A+");
                addEnrollment(ps, 2, 4, 73, "B");
                addEnrollment(ps, 3, 1, 64, "C");
                addEnrollment(ps, 3, 3, 57, "D");
                addEnrollment(ps, 4, 1, 81, "A");
                addEnrollment(ps, 4, 5, null, null);
            }
        }
    }

    private static void addCourse(PreparedStatement ps, String code, String title,
                                  int credits) throws SQLException {
        ps.setString(1, code);
        ps.setString(2, title);
        ps.setInt(3, credits);
        ps.executeUpdate();
    }

    private static void addStudent(PreparedStatement ps, String roll, String name,
                                   String email, String phone) throws SQLException {
        ps.setString(1, roll);
        ps.setString(2, name);
        ps.setString(3, email);
        ps.setString(4, phone);
        ps.setDate(5, Date.valueOf(LocalDate.now().minusMonths(6)));
        ps.executeUpdate();
    }

    private static void addEnrollment(PreparedStatement ps, int studentId, int courseId,
                                      Integer marks, String grade) throws SQLException {
        ps.setInt(1, studentId);
        ps.setInt(2, courseId);
        if (marks == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, marks);
        ps.setString(4, grade);
        ps.executeUpdate();
    }

    private static int count(Connection c, String table) throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
