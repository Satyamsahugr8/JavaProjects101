import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Enrolments, marks, and the reports that read across students and courses. */
public class EnrollmentDao {

    private static final String SELECT_JOINED =
        "SELECT e.id, e.student_id, e.course_id, e.marks, e.grade," +
        "       s.roll_no, s.name AS student_name, c.code, c.title, c.credits" +
        " FROM enrollment e" +
        " JOIN student s ON s.id = e.student_id" +
        " JOIN course  c ON c.id = e.course_id";

    public List<Enrollment> findAll() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(SELECT_JOINED + " ORDER BY s.roll_no, c.code")) {
            List<Enrollment> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public List<Enrollment> findByStudent(int studentId) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_JOINED + " WHERE e.student_id = ? ORDER BY c.code")) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Enrollment> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    public boolean exists(int studentId, int courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM enrollment WHERE student_id = ? AND course_id = ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insert(int studentId, int courseId) throws SQLException {
        try (Connection c = Db.connect()) {
            return insert(c, studentId, courseId);
        }
    }

    public int insert(Connection c, int studentId, int courseId) throws SQLException {
        String sql = "INSERT INTO enrollment(student_id, course_id) VALUES (?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    /** Marks and grade always move together, so the two can never disagree. */
    public void recordMarks(int enrollmentId, int marks, String grade) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE enrollment SET marks = ?, grade = ? WHERE id = ?")) {
            ps.setInt(1, marks);
            ps.setString(2, grade);
            ps.setInt(3, enrollmentId);
            ps.executeUpdate();
        }
    }

    public void delete(int enrollmentId) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM enrollment WHERE id = ?")) {
            ps.setInt(1, enrollmentId);
            ps.executeUpdate();
        }
    }

    public Map<String, Integer> gradeDistribution() throws SQLException {
        String sql = "SELECT grade, COUNT(*) FROM enrollment WHERE grade IS NOT NULL" +
                     " GROUP BY grade ORDER BY grade";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            Map<String, Integer> out = new LinkedHashMap<>();
            while (rs.next()) out.put(rs.getString(1), rs.getInt(2));
            return out;
        }
    }

    /** Average marks per student, best first - the class ranking. */
    public Map<String, Double> ranking() throws SQLException {
        String sql = "SELECT s.name, AVG(CAST(e.marks AS DOUBLE)) AS avg_marks" +
                     " FROM enrollment e JOIN student s ON s.id = e.student_id" +
                     " WHERE e.marks IS NOT NULL" +
                     " GROUP BY s.name ORDER BY avg_marks DESC";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            Map<String, Double> out = new LinkedHashMap<>();
            while (rs.next()) out.put(rs.getString(1), rs.getDouble(2));
            return out;
        }
    }

    public int pendingMarksCount() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM enrollment WHERE marks IS NULL")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Enrollment map(ResultSet rs) throws SQLException {
        int marks = rs.getInt("marks");
        Integer boxed = rs.wasNull() ? null : marks;
        return new Enrollment(rs.getInt("id"), rs.getInt("student_id"), rs.getInt("course_id"),
                boxed, rs.getString("grade"), rs.getString("roll_no"), rs.getString("student_name"),
                rs.getString("code"), rs.getString("title"), rs.getInt("credits"));
    }
}
