import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The appointment table, including the joins that pull patient and doctor
 * details in with a single query instead of one lookup per row.
 */
public class AppointmentDao {

    private static final String SELECT_JOINED =
        "SELECT a.id, a.patient_id, a.doctor_id, a.appt_date, a.slot, a.status, a.fee, a.notes," +
        "       p.name AS patient_name, d.name AS doctor_name, d.specialty" +
        " FROM appointment a" +
        " JOIN patient p ON p.id = a.patient_id" +
        " JOIN doctor  d ON d.id = a.doctor_id";

    public List<Appointment> findAll() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(SELECT_JOINED + " ORDER BY a.appt_date DESC, a.slot")) {
            List<Appointment> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public List<Appointment> findByPatient(int patientId) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_JOINED + " WHERE a.patient_id = ? ORDER BY a.appt_date")) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Appointment> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    public List<Appointment> findByDate(LocalDate date) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_JOINED + " WHERE a.appt_date = ? ORDER BY a.slot")) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                List<Appointment> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    /** True when that doctor already has a live booking in that slot. */
    public boolean slotTaken(int doctorId, LocalDate date, String slot) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointment" +
                     " WHERE doctor_id = ? AND appt_date = ? AND slot = ? AND status <> ?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setDate(2, Date.valueOf(date));
            ps.setString(3, slot);
            ps.setString(4, Appointment.CANCELLED);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insert(Appointment a) throws SQLException {
        try (Connection c = Db.connect()) {
            return insert(c, a);
        }
    }

    /** Insert on a caller-supplied connection so it can join a transaction. */
    public int insert(Connection c, Appointment a) throws SQLException {
        String sql = "INSERT INTO appointment(patient_id, doctor_id, appt_date, slot, status, fee, notes)" +
                     " VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setDate(3, Date.valueOf(a.getDate()));
            ps.setString(4, a.getSlot());
            ps.setString(5, a.getStatus());
            ps.setDouble(6, a.getFee());
            ps.setString(7, a.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    a.setId(keys.getInt(1));
                    return a.getId();
                }
            }
            return 0;
        }
    }

    public void updateStatus(int id, String status) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE appointment SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM appointment WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Money actually earned: the fees of completed appointments, grouped by specialty. */
    public Map<String, Double> revenueBySpecialty() throws SQLException {
        String sql = "SELECT d.specialty, SUM(a.fee) AS total" +
                     " FROM appointment a JOIN doctor d ON d.id = a.doctor_id" +
                     " WHERE a.status = ?" +
                     " GROUP BY d.specialty ORDER BY total DESC";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Appointment.COMPLETED);
            try (ResultSet rs = ps.executeQuery()) {
                Map<String, Double> out = new LinkedHashMap<>();
                while (rs.next()) out.put(rs.getString("specialty"), rs.getDouble("total"));
                return out;
            }
        }
    }

    public Map<String, Integer> countByStatus() throws SQLException {
        String sql = "SELECT status, COUNT(*) AS n FROM appointment GROUP BY status ORDER BY status";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            Map<String, Integer> out = new LinkedHashMap<>();
            while (rs.next()) out.put(rs.getString("status"), rs.getInt("n"));
            return out;
        }
    }

    public double totalRevenue() throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COALESCE(SUM(fee), 0) FROM appointment WHERE status = ?")) {
            ps.setString(1, Appointment.COMPLETED);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    private Appointment map(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getInt("id"));
        a.setPatientId(rs.getInt("patient_id"));
        a.setDoctorId(rs.getInt("doctor_id"));
        a.setDate(rs.getDate("appt_date").toLocalDate());
        a.setSlot(rs.getString("slot"));
        a.setStatus(rs.getString("status"));
        a.setFee(rs.getDouble("fee"));
        a.setNotes(rs.getString("notes"));
        a.setPatientName(rs.getString("patient_name"));
        a.setDoctorName(rs.getString("doctor_name"));
        a.setSpecialty(rs.getString("specialty"));
        return a;
    }
}
