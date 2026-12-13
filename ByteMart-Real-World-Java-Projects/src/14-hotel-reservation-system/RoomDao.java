import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Every SQL statement about rooms, including the availability search. */
public class RoomDao {

    public List<Room> findAll() throws SQLException {
        String sql = "SELECT id, room_no, room_type, rate, capacity FROM room ORDER BY room_no";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            List<Room> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public Room findById(int id) throws SQLException {
        String sql = "SELECT id, room_no, room_type, rate, capacity FROM room WHERE id = ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /**
     * Rooms with no live booking that clashes with the requested dates.
     * Two stays overlap when one starts before the other ends, and vice versa.
     */
    public List<Room> findAvailable(LocalDate checkIn, LocalDate checkOut) throws SQLException {
        String sql =
            "SELECT r.id, r.room_no, r.room_type, r.rate, r.capacity FROM room r" +
            " WHERE NOT EXISTS (" +
            "   SELECT 1 FROM reservation v" +
            "    WHERE v.room_id = r.id AND v.status <> ?" +
            "      AND v.check_in < ? AND v.check_out > ?)" +
            " ORDER BY r.room_no";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Reservation.CANCELLED);
            ps.setDate(2, Date.valueOf(checkOut));
            ps.setDate(3, Date.valueOf(checkIn));
            try (ResultSet rs = ps.executeQuery()) {
                List<Room> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    public int insert(Room r) throws SQLException {
        String sql = "INSERT INTO room(room_no, room_type, rate, capacity) VALUES (?,?,?,?)";
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.number());
            ps.setString(2, r.type());
            ps.setDouble(3, r.rate());
            ps.setInt(4, r.capacity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void update(Room r) throws SQLException {
        String sql = "UPDATE room SET room_no=?, room_type=?, rate=?, capacity=? WHERE id=?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.number());
            ps.setString(2, r.type());
            ps.setDouble(3, r.rate());
            ps.setInt(4, r.capacity());
            ps.setInt(5, r.id());
            ps.executeUpdate();
        }
    }

    /** A room with booking history stays on the books. */
    public boolean delete(int id) throws SQLException {
        try (Connection c = Db.connect()) {
            try (PreparedStatement check = c.prepareStatement(
                    "SELECT COUNT(*) FROM reservation WHERE room_id = ?")) {
                check.setInt(1, id);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) return false;
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM room WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            return true;
        }
    }

    public int count() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM room")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** How many rooms of each type we own - used by the dashboard. */
    public Map<String, Integer> countByType() throws SQLException {
        String sql = "SELECT room_type, COUNT(*) AS n FROM room GROUP BY room_type ORDER BY room_type";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            Map<String, Integer> out = new LinkedHashMap<>();
            while (rs.next()) out.put(rs.getString(1), rs.getInt(2));
            return out;
        }
    }

    private Room map(ResultSet rs) throws SQLException {
        return new Room(rs.getInt("id"), rs.getString("room_no"), rs.getString("room_type"),
                rs.getDouble("rate"), rs.getInt("capacity"));
    }
}
