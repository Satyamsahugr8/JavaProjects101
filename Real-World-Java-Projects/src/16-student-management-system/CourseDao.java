import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Every SQL statement about courses. */
public class CourseDao {

    public List<Course> findAll() throws SQLException {
        String sql = "SELECT id, code, title, credits FROM course ORDER BY code";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            List<Course> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public Course findById(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id, code, title, credits FROM course WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Course c0) throws SQLException {
        String sql = "INSERT INTO course(code, title, credits) VALUES (?,?,?)";
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c0.code());
            ps.setString(2, c0.title());
            ps.setInt(3, c0.credits());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void update(Course c0) throws SQLException {
        String sql = "UPDATE course SET code=?, title=?, credits=? WHERE id=?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, c0.code());
            ps.setString(2, c0.title());
            ps.setInt(3, c0.credits());
            ps.setInt(4, c0.id());
            ps.executeUpdate();
        }
    }

    /** A course somebody is enrolled in cannot be dropped from the syllabus. */
    public boolean delete(int id) throws SQLException {
        try (Connection c = Db.connect()) {
            try (PreparedStatement check = c.prepareStatement(
                    "SELECT COUNT(*) FROM enrollment WHERE course_id = ?")) {
                check.setInt(1, id);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) return false;
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM course WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            return true;
        }
    }

    public int count() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM course")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** Class average per subject - the database does the arithmetic. */
    public Map<String, Double> averageMarksByCourse() throws SQLException {
        String sql = "SELECT c.code, AVG(CAST(e.marks AS DOUBLE)) AS avg_marks" +
                     " FROM enrollment e JOIN course c ON c.id = e.course_id" +
                     " WHERE e.marks IS NOT NULL" +
                     " GROUP BY c.code ORDER BY avg_marks DESC";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            Map<String, Double> out = new LinkedHashMap<>();
            while (rs.next()) out.put(rs.getString(1), rs.getDouble(2));
            return out;
        }
    }

    private Course map(ResultSet rs) throws SQLException {
        return new Course(rs.getInt("id"), rs.getString("code"),
                rs.getString("title"), rs.getInt("credits"));
    }
}
