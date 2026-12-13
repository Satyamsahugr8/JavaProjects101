import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;

/** Owns the database: connection settings, the schema, and the timetable it starts with. */
public final class Db {

    private static final String URL = "jdbc:h2:./data/railway;AUTO_SERVER=TRUE";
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
        return Path.of("data", "railway.mv.db").toAbsolutePath().toString();
    }

    public static void init() throws SQLException {
        String train =
            "CREATE TABLE IF NOT EXISTS train (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  train_no VARCHAR(8) NOT NULL UNIQUE," +
            "  name VARCHAR(60) NOT NULL," +
            "  source VARCHAR(40) NOT NULL," +
            "  destination VARCHAR(40) NOT NULL," +
            "  departs_at VARCHAR(5) NOT NULL," +
            "  total_seats INT NOT NULL," +
            "  fare DECIMAL(10,2) NOT NULL" +
            ")";

        // Several passengers can share one PNR, so pnr is indexed but not unique.
        // A seat, though, belongs to exactly one live booking on a given date.
        String booking =
            "CREATE TABLE IF NOT EXISTS booking (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  pnr VARCHAR(12) NOT NULL," +
            "  train_id INT NOT NULL," +
            "  passenger_name VARCHAR(80) NOT NULL," +
            "  age INT NOT NULL," +
            "  gender VARCHAR(10)," +
            "  travel_date DATE NOT NULL," +
            "  seat_no INT NOT NULL," +
            "  status VARCHAR(12) NOT NULL," +
            "  fare DECIMAL(10,2) NOT NULL," +
            "  refund DECIMAL(10,2)," +
            "  booked_on DATE NOT NULL," +
            "  CONSTRAINT fk_booking_train FOREIGN KEY (train_id) REFERENCES train(id)" +
            ")";

        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute(train);
            s.execute(booking);
            s.execute("CREATE INDEX IF NOT EXISTS idx_booking_pnr ON booking(pnr)");
            s.execute("CREATE INDEX IF NOT EXISTS idx_booking_trip ON booking(train_id, travel_date)");
        }
    }

    /** Fills a brand-new database with a timetable and a few passengers already booked. */
    public static void seedIfEmpty() throws SQLException {
        try (Connection c = connect()) {
            if (count(c, "train") > 0) return;

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO train(train_no, name, source, destination, departs_at," +
                    " total_seats, fare) VALUES (?,?,?,?,?,?,?)")) {
                addTrain(ps, "12951", "Rajdhani Express", "Mumbai", "Delhi", "17:00", 72, 2450);
                addTrain(ps, "12621", "Tamil Nadu Express", "Chennai", "Delhi", "22:30", 64, 1980);
                addTrain(ps, "12002", "Shatabdi Express", "Delhi", "Bhopal", "06:00", 56, 1640);
                addTrain(ps, "12841", "Coromandel Express", "Kolkata", "Chennai", "14:50", 60, 1520);
                addTrain(ps, "10001", "Heritage Special", "Kalka", "Shimla", "08:15", 4, 620);
            }

            LocalDate soon = LocalDate.now().plusDays(1);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO booking(pnr, train_id, passenger_name, age, gender, travel_date," +
                    " seat_no, status, fare, booked_on) VALUES (?,?,?,?,?,?,?,?,?,?)")) {
                addBooking(ps, "PNR20450011", 1, "Manish Agarwal", 41, "Male", soon, 1, 2450);
                addBooking(ps, "PNR20450011", 1, "Ritu Agarwal", 38, "Female", soon, 2, 2450);
                addBooking(ps, "PNR20450027", 2, "Selvam Iyer", 29, "Male", soon, 1, 1980);
                addBooking(ps, "PNR20450034", 3, "Ananya Roy", 24, "Female", soon, 1, 1640);
            }
        }
    }

    private static void addTrain(PreparedStatement ps, String no, String name, String from,
                                 String to, String departs, int seats, double fare)
            throws SQLException {
        ps.setString(1, no);
        ps.setString(2, name);
        ps.setString(3, from);
        ps.setString(4, to);
        ps.setString(5, departs);
        ps.setInt(6, seats);
        ps.setDouble(7, fare);
        ps.executeUpdate();
    }

    private static void addBooking(PreparedStatement ps, String pnr, int trainId, String name,
                                   int age, String gender, LocalDate date, int seat, double fare)
            throws SQLException {
        ps.setString(1, pnr);
        ps.setInt(2, trainId);
        ps.setString(3, name);
        ps.setInt(4, age);
        ps.setString(5, gender);
        ps.setDate(6, Date.valueOf(date));
        ps.setInt(7, seat);
        ps.setString(8, "CONFIRMED");
        ps.setDouble(9, fare);
        ps.setDate(10, Date.valueOf(LocalDate.now()));
        ps.executeUpdate();
    }

    private static int count(Connection c, String table) throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
