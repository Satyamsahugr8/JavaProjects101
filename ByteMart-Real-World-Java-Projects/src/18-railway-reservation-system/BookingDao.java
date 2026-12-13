import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Bookings: the seat map, the PNR lookup, and the money reports. */
public class BookingDao {

    private static final String SELECT_JOINED =
        "SELECT b.id, b.pnr, b.train_id, b.passenger_name, b.age, b.gender, b.travel_date," +
        "       b.seat_no, b.status, b.fare, b.refund, b.booked_on, t.train_no, t.name AS train_name" +
        " FROM booking b JOIN train t ON t.id = b.train_id";

    public List<Booking> findAll() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                     SELECT_JOINED + " ORDER BY b.travel_date DESC, b.id DESC")) {
            List<Booking> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public List<Booking> findByPnr(String pnr) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_JOINED + " WHERE b.pnr = ? ORDER BY b.seat_no")) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                List<Booking> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    public List<Booking> findByTrip(int trainId, LocalDate date) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_JOINED + " WHERE b.train_id = ? AND b.travel_date = ?" +
                     " ORDER BY b.seat_no")) {
            ps.setInt(1, trainId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                List<Booking> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    /** Seat numbers already taken on that service, read inside the caller's transaction. */
    public List<Integer> takenSeats(Connection c, int trainId, LocalDate date) throws SQLException {
        String sql = "SELECT seat_no FROM booking" +
                     " WHERE train_id = ? AND travel_date = ? AND status = ? ORDER BY seat_no";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, trainId);
            ps.setDate(2, Date.valueOf(date));
            ps.setString(3, Booking.CONFIRMED);
            try (ResultSet rs = ps.executeQuery()) {
                List<Integer> out = new ArrayList<>();
                while (rs.next()) out.add(rs.getInt(1));
                return out;
            }
        }
    }

    /** Written on the caller's connection so a whole party is booked as one unit. */
    public int insert(Connection c, String pnr, int trainId, Passenger p, LocalDate date,
                      int seatNo, double fare) throws SQLException {
        String sql = "INSERT INTO booking(pnr, train_id, passenger_name, age, gender," +
                     " travel_date, seat_no, status, fare, booked_on) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pnr);
            ps.setInt(2, trainId);
            ps.setString(3, p.name());
            ps.setInt(4, p.age());
            ps.setString(5, p.gender());
            ps.setDate(6, Date.valueOf(date));
            ps.setInt(7, seatNo);
            ps.setString(8, Booking.CONFIRMED);
            ps.setDouble(9, fare);
            ps.setDate(10, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void cancel(Connection c, int bookingId, double refund) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE booking SET status = ?, refund = ? WHERE id = ?")) {
            ps.setString(1, Booking.CANCELLED);
            ps.setDouble(2, refund);
            ps.setInt(3, bookingId);
            ps.executeUpdate();
        }
    }

    public void deleteByPnr(String pnr) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM booking WHERE pnr = ?")) {
            ps.setString(1, pnr);
            ps.executeUpdate();
        }
    }

    public boolean pnrExists(String pnr) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM booking WHERE pnr = ?")) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int confirmedCount() throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM booking WHERE status = ?")) {
            ps.setString(1, Booking.CONFIRMED);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public double ticketRevenue() throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COALESCE(SUM(fare), 0) FROM booking WHERE status = ?")) {
            ps.setString(1, Booking.CONFIRMED);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    public double refundsPaid() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                     "SELECT COALESCE(SUM(refund), 0) FROM booking WHERE refund IS NOT NULL")) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    public Map<String, Double> revenueByTrain() throws SQLException {
        String sql = "SELECT t.name, SUM(b.fare) AS total" +
                     " FROM booking b JOIN train t ON t.id = b.train_id" +
                     " WHERE b.status = ? GROUP BY t.name ORDER BY total DESC";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Booking.CONFIRMED);
            try (ResultSet rs = ps.executeQuery()) {
                Map<String, Double> out = new LinkedHashMap<>();
                while (rs.next()) out.put(rs.getString(1), rs.getDouble(2));
                return out;
            }
        }
    }

    public Map<String, Integer> countByStatus() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                     "SELECT status, COUNT(*) FROM booking GROUP BY status ORDER BY status")) {
            Map<String, Integer> out = new LinkedHashMap<>();
            while (rs.next()) out.put(rs.getString(1), rs.getInt(2));
            return out;
        }
    }

    private Booking map(ResultSet rs) throws SQLException {
        double refund = rs.getDouble("refund");
        Double boxed = rs.wasNull() ? null : refund;
        return new Booking(rs.getInt("id"), rs.getString("pnr"), rs.getInt("train_id"),
                rs.getString("passenger_name"), rs.getInt("age"), rs.getString("gender"),
                rs.getDate("travel_date").toLocalDate(), rs.getInt("seat_no"),
                rs.getString("status"), rs.getDouble("fare"), boxed,
                rs.getDate("booked_on").toLocalDate(), rs.getString("train_no"),
                rs.getString("train_name"));
    }
}
