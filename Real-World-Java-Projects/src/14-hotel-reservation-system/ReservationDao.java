import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Bookings: the joins, the clash check, and the money reports. */
public class ReservationDao {

    private static final String SELECT_JOINED =
        "SELECT v.id, v.guest_id, v.room_id, v.check_in, v.check_out, v.status," +
        "       v.nightly_rate, v.total_amount," +
        "       g.name AS guest_name, r.room_no, r.room_type" +
        " FROM reservation v" +
        " JOIN guest g ON g.id = v.guest_id" +
        " JOIN room  r ON r.id = v.room_id";

    public List<Reservation> findAll() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(SELECT_JOINED + " ORDER BY v.check_in DESC, r.room_no")) {
            List<Reservation> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public Reservation findById(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(SELECT_JOINED + " WHERE v.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Everybody due to arrive on a given day. */
    public List<Reservation> arrivingOn(LocalDate date) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_JOINED + " WHERE v.check_in = ? AND v.status <> ? ORDER BY r.room_no")) {
            ps.setDate(1, Date.valueOf(date));
            ps.setString(2, Reservation.CANCELLED);
            try (ResultSet rs = ps.executeQuery()) {
                List<Reservation> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    /** True when this room already has a live booking that overlaps these dates. */
    public boolean clashes(int roomId, LocalDate checkIn, LocalDate checkOut) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservation" +
                     " WHERE room_id = ? AND status <> ?" +
                     "   AND check_in < ? AND check_out > ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setString(2, Reservation.CANCELLED);
            ps.setDate(3, Date.valueOf(checkOut));
            ps.setDate(4, Date.valueOf(checkIn));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insert(Reservation v) throws SQLException {
        try (Connection c = Db.connect()) {
            return insert(c, v);
        }
    }

    public int insert(Connection c, Reservation v) throws SQLException {
        String sql = "INSERT INTO reservation(guest_id, room_id, check_in, check_out, status," +
                     " nightly_rate, total_amount) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, v.guestId());
            ps.setInt(2, v.roomId());
            ps.setDate(3, Date.valueOf(v.checkIn()));
            ps.setDate(4, Date.valueOf(v.checkOut()));
            ps.setString(5, v.status());
            ps.setDouble(6, v.nightlyRate());
            ps.setDouble(7, v.totalAmount());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void updateStatus(int id, String status) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE reservation SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /** Rooms with somebody in them right now. */
    public int occupiedOn(LocalDate date) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT room_id) FROM reservation" +
                     " WHERE status = ? AND check_in <= ? AND check_out > ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Reservation.CHECKED_IN);
            ps.setDate(2, Date.valueOf(date));
            ps.setDate(3, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public Map<String, Double> revenueByRoomType() throws SQLException {
        String sql = "SELECT r.room_type, SUM(v.total_amount) AS total" +
                     " FROM reservation v JOIN room r ON r.id = v.room_id" +
                     " WHERE v.status = ?" +
                     " GROUP BY r.room_type ORDER BY total DESC";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Reservation.CHECKED_OUT);
            try (ResultSet rs = ps.executeQuery()) {
                Map<String, Double> out = new LinkedHashMap<>();
                while (rs.next()) out.put(rs.getString(1), rs.getDouble(2));
                return out;
            }
        }
    }

    public Map<String, Integer> countByStatus() throws SQLException {
        String sql = "SELECT status, COUNT(*) FROM reservation GROUP BY status ORDER BY status";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            Map<String, Integer> out = new LinkedHashMap<>();
            while (rs.next()) out.put(rs.getString(1), rs.getInt(2));
            return out;
        }
    }

    public double totalRevenue() throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COALESCE(SUM(total_amount), 0) FROM reservation WHERE status = ?")) {
            ps.setString(1, Reservation.CHECKED_OUT);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    private Reservation map(ResultSet rs) throws SQLException {
        return new Reservation(
                rs.getInt("id"), rs.getInt("guest_id"), rs.getInt("room_id"),
                rs.getDate("check_in").toLocalDate(), rs.getDate("check_out").toLocalDate(),
                rs.getString("status"), rs.getDouble("nightly_rate"), rs.getDouble("total_amount"),
                rs.getString("guest_name"), rs.getString("room_no"), rs.getString("room_type"));
    }
}
