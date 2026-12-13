import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The stock ledger: every goods-in and goods-out entry, newest first. */
public class MovementDao {

    private static final String SELECT_JOINED =
        "SELECT m.id, m.product_id, m.move_type, m.quantity, m.moved_on, m.note," +
        "       p.sku, p.name AS product_name" +
        " FROM stock_movement m JOIN product p ON p.id = m.product_id";

    public List<StockMovement> recent(int limit) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_JOINED + " ORDER BY m.moved_on DESC, m.id DESC LIMIT ?")) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<StockMovement> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    public List<StockMovement> forProduct(int productId) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_JOINED + " WHERE m.product_id = ? ORDER BY m.moved_on DESC, m.id DESC")) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                List<StockMovement> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    /** Always written on the caller's connection: a movement is half of a transaction. */
    public int insert(Connection c, int productId, String type, int quantity, String note)
            throws SQLException {
        String sql = "INSERT INTO stock_movement(product_id, move_type, quantity, moved_on, note)" +
                     " VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, productId);
            ps.setString(2, type);
            ps.setInt(3, quantity);
            ps.setDate(4, Date.valueOf(LocalDate.now()));
            ps.setString(5, note);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public Map<String, Integer> totalsByType() throws SQLException {
        String sql = "SELECT move_type, COALESCE(SUM(quantity), 0) FROM stock_movement" +
                     " GROUP BY move_type ORDER BY move_type";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            Map<String, Integer> out = new LinkedHashMap<>();
            while (rs.next()) out.put(rs.getString(1), rs.getInt(2));
            return out;
        }
    }

    /** The products that have moved the most units out - what actually sells. */
    public Map<String, Integer> topIssued(int limit) throws SQLException {
        String sql = "SELECT p.name, SUM(m.quantity) AS units" +
                     " FROM stock_movement m JOIN product p ON p.id = m.product_id" +
                     " WHERE m.move_type = ? GROUP BY p.name ORDER BY units DESC LIMIT ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, StockMovement.OUT);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                Map<String, Integer> out = new LinkedHashMap<>();
                while (rs.next()) out.put(rs.getString(1), rs.getInt(2));
                return out;
            }
        }
    }

    private StockMovement map(ResultSet rs) throws SQLException {
        return new StockMovement(rs.getInt("id"), rs.getInt("product_id"), rs.getString("move_type"),
                rs.getInt("quantity"), rs.getDate("moved_on").toLocalDate(), rs.getString("note"),
                rs.getString("sku"), rs.getString("product_name"));
    }
}
