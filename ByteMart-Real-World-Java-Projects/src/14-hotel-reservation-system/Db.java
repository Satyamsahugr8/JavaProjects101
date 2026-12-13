import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;

/** Owns the database: connection settings, the schema, and the opening-day data. */
public final class Db {

    private static final String URL = "jdbc:h2:./data/hotel;AUTO_SERVER=TRUE";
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
        return Path.of("data", "hotel.mv.db").toAbsolutePath().toString();
    }

    public static void init() throws SQLException {
        String room =
            "CREATE TABLE IF NOT EXISTS room (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  room_no VARCHAR(10) NOT NULL UNIQUE," +
            "  room_type VARCHAR(20) NOT NULL," +
            "  rate DECIMAL(10,2) NOT NULL," +
            "  capacity INT NOT NULL" +
            ")";

        String guest =
            "CREATE TABLE IF NOT EXISTS guest (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  name VARCHAR(80) NOT NULL," +
            "  phone VARCHAR(20)," +
            "  email VARCHAR(80)," +
            "  city VARCHAR(40)" +
            ")";

        String reservation =
            "CREATE TABLE IF NOT EXISTS reservation (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  guest_id INT NOT NULL," +
            "  room_id INT NOT NULL," +
            "  check_in DATE NOT NULL," +
            "  check_out DATE NOT NULL," +
            "  status VARCHAR(20) NOT NULL," +
            "  nightly_rate DECIMAL(10,2) NOT NULL," +
            "  total_amount DECIMAL(10,2) NOT NULL," +
            "  CONSTRAINT fk_res_guest FOREIGN KEY (guest_id)" +
            "      REFERENCES guest(id) ON DELETE CASCADE," +
            "  CONSTRAINT fk_res_room FOREIGN KEY (room_id) REFERENCES room(id)" +
            ")";

        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute(room);
            s.execute(guest);
            s.execute(reservation);
        }
    }

    /** Fills a brand-new database with rooms, guests and a few live reservations. */
    public static void seedIfEmpty() throws SQLException {
        try (Connection c = connect()) {
            if (count(c, "room") > 0) return;

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO room(room_no, room_type, rate, capacity) VALUES (?,?,?,?)")) {
                addRoom(ps, "101", "Standard", 2400, 2);
                addRoom(ps, "102", "Standard", 2400, 2);
                addRoom(ps, "103", "Deluxe", 3800, 3);
                addRoom(ps, "201", "Deluxe", 3800, 3);
                addRoom(ps, "202", "Suite", 6500, 4);
                addRoom(ps, "301", "Suite", 7200, 4);
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO guest(name, phone, email, city) VALUES (?,?,?,?)")) {
                addGuest(ps, "Rahul Deshmukh", "98200 71001", "rahul.d@example.com", "Mumbai");
                addGuest(ps, "Sneha Pillai", "98200 71002", "sneha.p@example.com", "Kochi");
                addGuest(ps, "Imran Qureshi", "98200 71003", "imran.q@example.com", "Lucknow");
                addGuest(ps, "Tara Bhatia", "98200 71004", "tara.b@example.com", "Chandigarh");
            }

            LocalDate today = LocalDate.now();
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO reservation(guest_id, room_id, check_in, check_out, status," +
                    " nightly_rate, total_amount) VALUES (?,?,?,?,?,?,?)")) {
                addReservation(ps, 1, 1, today.minusDays(1), today.plusDays(2), "CHECKED_IN", 2400, 7200);
                addReservation(ps, 2, 3, today, today.plusDays(3), "RESERVED", 3800, 11400);
                addReservation(ps, 3, 5, today.minusDays(4), today.minusDays(1), "CHECKED_OUT", 6500, 19500);
            }
        }
    }

    private static void addRoom(PreparedStatement ps, String no, String type,
                                double rate, int capacity) throws SQLException {
        ps.setString(1, no);
        ps.setString(2, type);
        ps.setDouble(3, rate);
        ps.setInt(4, capacity);
        ps.executeUpdate();
    }

    private static void addGuest(PreparedStatement ps, String name, String phone,
                                 String email, String city) throws SQLException {
        ps.setString(1, name);
        ps.setString(2, phone);
        ps.setString(3, email);
        ps.setString(4, city);
        ps.executeUpdate();
    }

    private static void addReservation(PreparedStatement ps, int guestId, int roomId,
                                       LocalDate in, LocalDate out, String status,
                                       double rate, double total) throws SQLException {
        ps.setInt(1, guestId);
        ps.setInt(2, roomId);
        ps.setDate(3, Date.valueOf(in));
        ps.setDate(4, Date.valueOf(out));
        ps.setString(5, status);
        ps.setDouble(6, rate);
        ps.setDouble(7, total);
        ps.executeUpdate();
    }

    private static int count(Connection c, String table) throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
