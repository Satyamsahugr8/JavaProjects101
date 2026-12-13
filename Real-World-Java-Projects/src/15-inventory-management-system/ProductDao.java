import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The catalogue: joins to the supplier, the low-stock query, and stock valuation. */
public class ProductDao {

    private static final String SELECT_JOINED =
        "SELECT p.id, p.sku, p.name, p.supplier_id, p.price, p.quantity, p.reorder_level," +
        "       s.name AS supplier_name" +
        " FROM product p JOIN supplier s ON s.id = p.supplier_id";

    public List<Product> findAll() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(SELECT_JOINED + " ORDER BY p.sku")) {
            List<Product> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public List<Product> search(String term) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(SELECT_JOINED +
                     " WHERE LOWER(p.sku) LIKE ? OR LOWER(p.name) LIKE ? ORDER BY p.sku")) {
            String like = "%" + term.toLowerCase() + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    /** Everything at or below its re-order level - the buying list. */
    public List<Product> findLowStock() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(SELECT_JOINED +
                     " WHERE p.quantity <= p.reorder_level ORDER BY p.quantity")) {
            List<Product> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public Product findById(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(SELECT_JOINED + " WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Reads the stock figure inside an open transaction, so nobody else can slip in. */
    public int quantityOf(Connection c, int productId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT quantity FROM product WHERE id = ? FOR UPDATE")) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    public void changeQuantity(Connection c, int productId, int delta) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE product SET quantity = quantity + ? WHERE id = ?")) {
            ps.setInt(1, delta);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }

    public int insert(Product p) throws SQLException {
        String sql = "INSERT INTO product(sku, name, supplier_id, price, quantity, reorder_level)" +
                     " VALUES (?,?,?,?,?,?)";
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.sku());
            ps.setString(2, p.name());
            ps.setInt(3, p.supplierId());
            ps.setDouble(4, p.price());
            ps.setInt(5, p.quantity());
            ps.setInt(6, p.reorderLevel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    /** Stock is never edited by hand here - only the movements move it. */
    public void update(Product p) throws SQLException {
        String sql = "UPDATE product SET sku=?, name=?, supplier_id=?, price=?, reorder_level=?" +
                     " WHERE id=?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.sku());
            ps.setString(2, p.name());
            ps.setInt(3, p.supplierId());
            ps.setDouble(4, p.price());
            ps.setInt(5, p.reorderLevel());
            ps.setInt(6, p.id());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM product WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM product")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public double stockValue() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COALESCE(SUM(price * quantity), 0) FROM product")) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    /** What our money is tied up in, supplier by supplier. */
    public Map<String, Double> valueBySupplier() throws SQLException {
        String sql = "SELECT s.name, SUM(p.price * p.quantity) AS stock_value" +
                     " FROM product p JOIN supplier s ON s.id = p.supplier_id" +
                     " GROUP BY s.name ORDER BY stock_value DESC";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            Map<String, Double> out = new LinkedHashMap<>();
            while (rs.next()) out.put(rs.getString(1), rs.getDouble(2));
            return out;
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        return new Product(rs.getInt("id"), rs.getString("sku"), rs.getString("name"),
                rs.getInt("supplier_id"), rs.getDouble("price"), rs.getInt("quantity"),
                rs.getInt("reorder_level"), rs.getString("supplier_name"));
    }
}
