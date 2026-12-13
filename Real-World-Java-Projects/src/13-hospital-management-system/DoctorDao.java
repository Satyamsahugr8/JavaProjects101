import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** All the SQL for the doctor table. */
public class DoctorDao {

    public List<Doctor> findAll() throws SQLException {
        String sql = "SELECT id, name, specialty, fee, phone FROM doctor ORDER BY id";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            List<Doctor> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public Doctor findById(int id) throws SQLException {
        String sql = "SELECT id, name, specialty, fee, phone FROM doctor WHERE id = ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Doctor d) throws SQLException {
        String sql = "INSERT INTO doctor(name, specialty, fee, phone) VALUES (?,?,?,?)";
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getName());
            ps.setString(2, d.getSpecialty());
            ps.setDouble(3, d.getFee());
            ps.setString(4, d.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    d.setId(keys.getInt(1));
                    return d.getId();
                }
            }
            return 0;
        }
    }

    public void update(Doctor d) throws SQLException {
        String sql = "UPDATE doctor SET name=?, specialty=?, fee=?, phone=? WHERE id=?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getName());
            ps.setString(2, d.getSpecialty());
            ps.setDouble(3, d.getFee());
            ps.setString(4, d.getPhone());
            ps.setInt(5, d.getId());
            ps.executeUpdate();
        }
    }

    /** Refuses to delete a doctor who still has appointments on file. */
    public boolean delete(int id) throws SQLException {
        try (Connection c = Db.connect()) {
            try (PreparedStatement check = c.prepareStatement(
                    "SELECT COUNT(*) FROM appointment WHERE doctor_id = ?")) {
                check.setInt(1, id);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) return false;
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM doctor WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            return true;
        }
    }

    public int count() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM doctor")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Doctor map(ResultSet rs) throws SQLException {
        return new Doctor(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("specialty"),
                rs.getDouble("fee"),
                rs.getString("phone"));
    }
}
