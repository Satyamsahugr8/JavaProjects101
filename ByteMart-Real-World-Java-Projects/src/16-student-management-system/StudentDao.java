import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Every SQL statement about students. */
public class StudentDao {

    public List<Student> findAll() throws SQLException {
        String sql = "SELECT id, roll_no, name, email, phone, admitted_on FROM student ORDER BY roll_no";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            List<Student> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public List<Student> search(String term) throws SQLException {
        String sql = "SELECT id, roll_no, name, email, phone, admitted_on FROM student" +
                     " WHERE LOWER(name) LIKE ? OR LOWER(roll_no) LIKE ? ORDER BY roll_no";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + term.toLowerCase() + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                List<Student> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    public int insert(Student s0) throws SQLException {
        try (Connection c = Db.connect()) {
            return insert(c, s0);
        }
    }

    /** Insert on a caller-supplied connection so admission can be one transaction. */
    public int insert(Connection c, Student s0) throws SQLException {
        String sql = "INSERT INTO student(roll_no, name, email, phone, admitted_on)" +
                     " VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s0.rollNo());
            ps.setString(2, s0.name());
            ps.setString(3, s0.email());
            ps.setString(4, s0.phone());
            ps.setDate(5, Date.valueOf(s0.admittedOn() == null ? LocalDate.now() : s0.admittedOn()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void update(Student s0) throws SQLException {
        String sql = "UPDATE student SET roll_no=?, name=?, email=?, phone=? WHERE id=?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s0.rollNo());
            ps.setString(2, s0.name());
            ps.setString(3, s0.email());
            ps.setString(4, s0.phone());
            ps.setInt(5, s0.id());
            ps.executeUpdate();
        }
    }

    /** Removing a student also removes their enrolments (ON DELETE CASCADE). */
    public void delete(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM student WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM student")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(rs.getInt("id"), rs.getString("roll_no"), rs.getString("name"),
                rs.getString("email"), rs.getString("phone"),
                rs.getDate("admitted_on").toLocalDate());
    }
}
