import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Every SQL statement about suppliers. */
public class SupplierDao {

    public List<Supplier> findAll() throws SQLException {
        String sql = "SELECT id, name, phone, city FROM supplier ORDER BY name";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            List<Supplier> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public int insert(Supplier s) throws SQLException {
        String sql = "INSERT INTO supplier(name, phone, city) VALUES (?,?,?)";
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.name());
            ps.setString(2, s.phone());
            ps.setString(3, s.city());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void update(Supplier s) throws SQLException {
        String sql = "UPDATE supplier SET name=?, phone=?, city=? WHERE id=?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.name());
            ps.setString(2, s.phone());
            ps.setString(3, s.city());
            ps.setInt(4, s.id());
            ps.executeUpdate();
        }
    }

    /** A supplier whose products are still stocked stays on the books. */
    public boolean delete(int id) throws SQLException {
        try (Connection c = Db.connect()) {
            try (PreparedStatement check = c.prepareStatement(
                    "SELECT COUNT(*) FROM product WHERE supplier_id = ?")) {
                check.setInt(1, id);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) return false;
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM supplier WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            return true;
        }
    }

    public int count() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM supplier")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Supplier map(ResultSet rs) throws SQLException {
        return new Supplier(rs.getInt("id"), rs.getString("name"),
                rs.getString("phone"), rs.getString("city"));
    }
}
