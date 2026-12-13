import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Every SQL statement about guests. */
public class GuestDao {

    public List<Guest> findAll() throws SQLException {
        String sql = "SELECT id, name, phone, email, city FROM guest ORDER BY id";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            List<Guest> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public List<Guest> search(String term) throws SQLException {
        String sql = "SELECT id, name, phone, email, city FROM guest" +
                     " WHERE LOWER(name) LIKE ? OR LOWER(city) LIKE ? ORDER BY id";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + term.toLowerCase() + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                List<Guest> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    public int insert(Guest g) throws SQLException {
        try (Connection c = Db.connect()) {
            return insert(c, g);
        }
    }

    /** Insert on a caller-supplied connection so it can join a transaction. */
    public int insert(Connection c, Guest g) throws SQLException {
        String sql = "INSERT INTO guest(name, phone, email, city) VALUES (?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, g.name());
            ps.setString(2, g.phone());
            ps.setString(3, g.email());
            ps.setString(4, g.city());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void update(Guest g) throws SQLException {
        String sql = "UPDATE guest SET name=?, phone=?, email=?, city=? WHERE id=?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, g.name());
            ps.setString(2, g.phone());
            ps.setString(3, g.email());
            ps.setString(4, g.city());
            ps.setInt(5, g.id());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM guest WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM guest")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Guest map(ResultSet rs) throws SQLException {
        return new Guest(rs.getInt("id"), rs.getString("name"), rs.getString("phone"),
                rs.getString("email"), rs.getString("city"));
    }
}
