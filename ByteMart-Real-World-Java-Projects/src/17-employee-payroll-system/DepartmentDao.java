import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Every SQL statement about departments. */
public class DepartmentDao {

    public List<Department> findAll() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT id, name FROM department ORDER BY name")) {
            List<Department> out = new ArrayList<>();
            while (rs.next()) out.add(new Department(rs.getInt(1), rs.getString(2)));
            return out;
        }
    }

    public int insert(Department d) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO department(name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void update(Department d) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE department SET name = ? WHERE id = ?")) {
            ps.setString(1, d.name());
            ps.setInt(2, d.id());
            ps.executeUpdate();
        }
    }

    /** A department with staff on it cannot be closed. */
    public boolean delete(int id) throws SQLException {
        try (Connection c = Db.connect()) {
            try (PreparedStatement check = c.prepareStatement(
                    "SELECT COUNT(*) FROM employee WHERE department_id = ?")) {
                check.setInt(1, id);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) return false;
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM department WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            return true;
        }
    }

    public int count() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM department")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
