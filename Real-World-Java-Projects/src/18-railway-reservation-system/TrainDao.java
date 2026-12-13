import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Every SQL statement about trains, including the seats-left calculation. */
public class TrainDao {

    private static final String COLUMNS =
        "id, train_no, name, source, destination, departs_at, total_seats, fare";

    public List<Train> findAll() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT " + COLUMNS + " FROM train ORDER BY train_no")) {
            List<Train> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public Train findById(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT " + COLUMNS + " FROM train WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /**
     * Seats left on every train for one date. The count of live bookings comes from a
     * correlated subquery, so the database does the counting rather than Java.
     */
    public List<Availability> availabilityOn(LocalDate date) throws SQLException {
        String sql =
            "SELECT t.id, t.train_no, t.name, t.source, t.destination, t.departs_at," +
            "       t.total_seats, t.fare," +
            "       t.total_seats - (SELECT COUNT(*) FROM booking b" +
            "            WHERE b.train_id = t.id AND b.travel_date = ? AND b.status = ?)" +
            "       AS seats_left" +
            " FROM train t ORDER BY t.train_no";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ps.setString(2, Booking.CONFIRMED);
            try (ResultSet rs = ps.executeQuery()) {
                List<Availability> out = new ArrayList<>();
                while (rs.next()) out.add(new Availability(map(rs), rs.getInt("seats_left")));
                return out;
            }
        }
    }

    public int insert(Train t) throws SQLException {
        String sql = "INSERT INTO train(train_no, name, source, destination, departs_at," +
                     " total_seats, fare) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, t);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void update(Train t) throws SQLException {
        String sql = "UPDATE train SET train_no=?, name=?, source=?, destination=?," +
                     " departs_at=?, total_seats=?, fare=? WHERE id=?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, t);
            ps.setInt(8, t.id());
            ps.executeUpdate();
        }
    }

    /** A train with passengers booked on it stays on the timetable. */
    public boolean delete(int id) throws SQLException {
        try (Connection c = Db.connect()) {
            try (PreparedStatement check = c.prepareStatement(
                    "SELECT COUNT(*) FROM booking WHERE train_id = ?")) {
                check.setInt(1, id);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) return false;
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM train WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            return true;
        }
    }

    public int count() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM train")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void bind(PreparedStatement ps, Train t) throws SQLException {
        ps.setString(1, t.number());
        ps.setString(2, t.name());
        ps.setString(3, t.source());
        ps.setString(4, t.destination());
        ps.setString(5, t.departsAt());
        ps.setInt(6, t.totalSeats());
        ps.setDouble(7, t.fare());
    }

    private Train map(ResultSet rs) throws SQLException {
        return new Train(rs.getInt("id"), rs.getString("train_no"), rs.getString("name"),
                rs.getString("source"), rs.getString("destination"), rs.getString("departs_at"),
                rs.getInt("total_seats"), rs.getDouble("fare"));
    }
}
