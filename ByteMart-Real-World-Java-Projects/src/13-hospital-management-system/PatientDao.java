import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * All the SQL for the patient table lives here - and nowhere else.
 * Every query uses a PreparedStatement, so user input can never become SQL.
 */
public class PatientDao {

    public List<Patient> findAll() throws SQLException {
        String sql = "SELECT id, name, age, gender, phone, ailment, registered_on" +
                     " FROM patient ORDER BY id";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            List<Patient> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public List<Patient> search(String term) throws SQLException {
        String sql = "SELECT id, name, age, gender, phone, ailment, registered_on FROM patient" +
                     " WHERE LOWER(name) LIKE ? OR LOWER(ailment) LIKE ? ORDER BY id";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + term.toLowerCase() + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                List<Patient> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    public Patient findById(int id) throws SQLException {
        String sql = "SELECT id, name, age, gender, phone, ailment, registered_on" +
                     " FROM patient WHERE id = ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Inserts and returns the id the database generated. */
    public int insert(Patient p) throws SQLException {
        String sql = "INSERT INTO patient(name, age, gender, phone, ailment, registered_on)" +
                     " VALUES (?,?,?,?,?,?)";
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, p);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                    return p.getId();
                }
            }
            return 0;
        }
    }

    /** Insert using a caller-supplied connection, so it can take part in a transaction. */
    public int insert(Connection c, Patient p) throws SQLException {
        String sql = "INSERT INTO patient(name, age, gender, phone, ailment, registered_on)" +
                     " VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, p);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                    return p.getId();
                }
            }
            return 0;
        }
    }

    public void update(Patient p) throws SQLException {
        String sql = "UPDATE patient SET name=?, age=?, gender=?, phone=?, ailment=? WHERE id=?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setInt(2, p.getAge());
            ps.setString(3, p.getGender());
            ps.setString(4, p.getPhone());
            ps.setString(5, p.getAilment());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    /** Deleting a patient also deletes their appointments (ON DELETE CASCADE). */
    public void delete(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM patient WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM patient")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void bind(PreparedStatement ps, Patient p) throws SQLException {
        ps.setString(1, p.getName());
        ps.setInt(2, p.getAge());
        ps.setString(3, p.getGender());
        ps.setString(4, p.getPhone());
        ps.setString(5, p.getAilment());
        LocalDate reg = p.getRegisteredOn() == null ? LocalDate.now() : p.getRegisteredOn();
        ps.setDate(6, Date.valueOf(reg));
    }

    private Patient map(ResultSet rs) throws SQLException {
        return new Patient(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("gender"),
                rs.getString("phone"),
                rs.getString("ailment"),
                rs.getDate("registered_on").toLocalDate());
    }
}
