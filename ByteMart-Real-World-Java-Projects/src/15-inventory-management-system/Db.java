import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;

/** Owns the database: connection settings, the schema, and the starting stock. */
public final class Db {

    private static final String URL = "jdbc:h2:./data/inventory;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private Db() { }

    public static Connection connect() throws SQLException {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (Exception e) {
            throw new SQLException("Could not create the data folder", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String location() {
        return Path.of("data", "inventory.mv.db").toAbsolutePath().toString();
    }

    public static void init() throws SQLException {
        String supplier =
            "CREATE TABLE IF NOT EXISTS supplier (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  name VARCHAR(80) NOT NULL," +
            "  phone VARCHAR(20)," +
            "  city VARCHAR(40)" +
            ")";

        String product =
            "CREATE TABLE IF NOT EXISTS product (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  sku VARCHAR(20) NOT NULL UNIQUE," +
            "  name VARCHAR(80) NOT NULL," +
            "  supplier_id INT NOT NULL," +
            "  price DECIMAL(10,2) NOT NULL," +
            "  quantity INT NOT NULL," +
            "  reorder_level INT NOT NULL," +
            "  CONSTRAINT fk_product_supplier FOREIGN KEY (supplier_id)" +
            "      REFERENCES supplier(id)" +
            ")";

        String movement =
            "CREATE TABLE IF NOT EXISTS stock_movement (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  product_id INT NOT NULL," +
            "  move_type VARCHAR(10) NOT NULL," +
            "  quantity INT NOT NULL," +
            "  moved_on DATE NOT NULL," +
            "  note VARCHAR(120)," +
            "  CONSTRAINT fk_move_product FOREIGN KEY (product_id)" +
            "      REFERENCES product(id) ON DELETE CASCADE" +
            ")";

        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute(supplier);
            s.execute(product);
            s.execute(movement);
        }
    }

    /** Fills a brand-new database with suppliers, stock and a little movement history. */
    public static void seedIfEmpty() throws SQLException {
        try (Connection c = connect()) {
            if (count(c, "supplier") > 0) return;

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO supplier(name, phone, city) VALUES (?,?,?)")) {
                addSupplier(ps, "Kirloskar Traders", "98230 51001", "Pune");
                addSupplier(ps, "Bharat Electricals", "98230 51002", "Delhi");
                addSupplier(ps, "Coastal Plastics", "98230 51003", "Surat");
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO product(sku, name, supplier_id, price, quantity, reorder_level)" +
                    " VALUES (?,?,?,?,?,?)")) {
                addProduct(ps, "BRG-6203", "Ball bearing 6203", 1, 145.00, 240, 50);
                addProduct(ps, "BLT-M10", "Hex bolt M10", 1, 12.50, 1800, 400);
                addProduct(ps, "WIR-2C15", "2-core cable 1.5mm", 2, 38.00, 60, 100);
                addProduct(ps, "SWT-16A", "Modular switch 16A", 2, 96.00, 320, 80);
                addProduct(ps, "PVC-90E", "PVC elbow 90mm", 3, 27.00, 45, 60);
                addProduct(ps, "PVC-TEE", "PVC tee joint", 3, 31.00, 500, 90);
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO stock_movement(product_id, move_type, quantity, moved_on, note)" +
                    " VALUES (?,?,?,?,?)")) {
                addMovement(ps, 1, "IN", 300, LocalDate.now().minusDays(20), "Opening stock");
                addMovement(ps, 1, "OUT", 60, LocalDate.now().minusDays(6), "Order #4471");
                addMovement(ps, 3, "IN", 200, LocalDate.now().minusDays(15), "Opening stock");
                addMovement(ps, 3, "OUT", 140, LocalDate.now().minusDays(3), "Site delivery");
                addMovement(ps, 5, "OUT", 55, LocalDate.now().minusDays(1), "Order #4488");
            }
        }
    }

    private static void addSupplier(PreparedStatement ps, String name, String phone,
                                    String city) throws SQLException {
        ps.setString(1, name);
        ps.setString(2, phone);
        ps.setString(3, city);
        ps.executeUpdate();
    }

    private static void addProduct(PreparedStatement ps, String sku, String name, int supplierId,
                                   double price, int qty, int reorder) throws SQLException {
        ps.setString(1, sku);
        ps.setString(2, name);
        ps.setInt(3, supplierId);
        ps.setDouble(4, price);
        ps.setInt(5, qty);
        ps.setInt(6, reorder);
        ps.executeUpdate();
    }

    private static void addMovement(PreparedStatement ps, int productId, String type, int qty,
                                    LocalDate on, String note) throws SQLException {
        ps.setInt(1, productId);
        ps.setString(2, type);
        ps.setInt(3, qty);
        ps.setDate(4, Date.valueOf(on));
        ps.setString(5, note);
        ps.executeUpdate();
    }

    private static int count(Connection c, String table) throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
