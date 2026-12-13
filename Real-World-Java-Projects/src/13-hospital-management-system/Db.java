import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;

/**
 * Owns the database: the JDBC connection, the schema, and the seed data.
 * Every other class talks to the database through a Connection handed out here.
 */
public final class Db {

    /** An embedded H2 database stored in ./data/hospital.mv.db next to the project. */
    private static final String URL = "jdbc:h2:./data/hospital;AUTO_SERVER=TRUE";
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
        return Path.of("data", "hospital.mv.db").toAbsolutePath().toString();
    }

    /** Creates the tables if they do not exist yet. Safe to call on every start-up. */
    public static void init() throws SQLException {
        String doctor =
            "CREATE TABLE IF NOT EXISTS doctor (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  name VARCHAR(80) NOT NULL," +
            "  specialty VARCHAR(60) NOT NULL," +
            "  fee DECIMAL(10,2) NOT NULL," +
            "  phone VARCHAR(20)" +
            ")";

        String patient =
            "CREATE TABLE IF NOT EXISTS patient (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  name VARCHAR(80) NOT NULL," +
            "  age INT NOT NULL," +
            "  gender VARCHAR(10)," +
            "  phone VARCHAR(20)," +
            "  ailment VARCHAR(120)," +
            "  registered_on DATE NOT NULL" +
            ")";

        String appointment =
            "CREATE TABLE IF NOT EXISTS appointment (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  patient_id INT NOT NULL," +
            "  doctor_id INT NOT NULL," +
            "  appt_date DATE NOT NULL," +
            "  slot VARCHAR(20) NOT NULL," +
            "  status VARCHAR(20) NOT NULL," +
            "  fee DECIMAL(10,2) NOT NULL," +
            "  notes VARCHAR(200)," +
            "  CONSTRAINT fk_appt_patient FOREIGN KEY (patient_id)" +
            "      REFERENCES patient(id) ON DELETE CASCADE," +
            "  CONSTRAINT fk_appt_doctor FOREIGN KEY (doctor_id)" +
            "      REFERENCES doctor(id)" +
            ")";

        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute(doctor);
            s.execute(patient);
            s.execute(appointment);
        }
    }

    /** Inserts a realistic starting set of doctors and patients, but only on a fresh database. */
    public static void seedIfEmpty() throws SQLException {
        try (Connection c = connect()) {
            if (count(c, "doctor") > 0) return;

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO doctor(name, specialty, fee, phone) VALUES (?,?,?,?)")) {
                addDoctor(ps, "Dr. Anjali Rao", "Cardiology", 800, "98110 22001");
                addDoctor(ps, "Dr. Vikram Mehta", "Dermatology", 500, "98110 22002");
                addDoctor(ps, "Dr. Suresh Iyer", "Orthopaedics", 650, "98110 22003");
                addDoctor(ps, "Dr. Fatima Khan", "Paediatrics", 550, "98110 22004");
                addDoctor(ps, "Dr. Rohit Nair", "General Medicine", 400, "98110 22005");
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO patient(name, age, gender, phone, ailment, registered_on)" +
                    " VALUES (?,?,?,?,?,?)")) {
                addPatient(ps, "Amit Sharma", 34, "Male", "99100 41001", "Chest pain");
                addPatient(ps, "Neha Verma", 28, "Female", "99100 41002", "Skin rash");
                addPatient(ps, "Ravi Kumar", 45, "Male", "99100 41003", "Knee injury");
                addPatient(ps, "Priya Nair", 31, "Female", "99100 41004", "Persistent fever");
                addPatient(ps, "Karan Singh", 8, "Male", "99100 41005", "Routine check-up");
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO appointment(patient_id, doctor_id, appt_date, slot, status, fee, notes)" +
                    " VALUES (?,?,?,?,?,?,?)")) {
                addAppointment(ps, 1, 1, java.time.LocalDate.now(), "10:00", "SCHEDULED", 800, "ECG advised");
                addAppointment(ps, 2, 2, java.time.LocalDate.now(), "11:00", "COMPLETED", 500, "Ointment prescribed");
                addAppointment(ps, 3, 3, java.time.LocalDate.now().plusDays(1), "09:30", "SCHEDULED", 650, "X-ray review");
                addAppointment(ps, 4, 5, java.time.LocalDate.now(), "12:00", "COMPLETED", 400, "Blood test done");
            }
        }
    }

    private static void addDoctor(PreparedStatement ps, String name, String specialty,
                                  double fee, String phone) throws SQLException {
        ps.setString(1, name);
        ps.setString(2, specialty);
        ps.setDouble(3, fee);
        ps.setString(4, phone);
        ps.executeUpdate();
    }

    private static void addPatient(PreparedStatement ps, String name, int age, String gender,
                                   String phone, String ailment) throws SQLException {
        ps.setString(1, name);
        ps.setInt(2, age);
        ps.setString(3, gender);
        ps.setString(4, phone);
        ps.setString(5, ailment);
        ps.setDate(6, Date.valueOf(java.time.LocalDate.now()));
        ps.executeUpdate();
    }

    private static void addAppointment(PreparedStatement ps, int patientId, int doctorId,
                                       java.time.LocalDate date, String slot, String status,
                                       double fee, String notes) throws SQLException {
        ps.setInt(1, patientId);
        ps.setInt(2, doctorId);
        ps.setDate(3, Date.valueOf(date));
        ps.setString(4, slot);
        ps.setString(5, status);
        ps.setDouble(6, fee);
        ps.setString(7, notes);
        ps.executeUpdate();
    }

    private static int count(Connection c, String table) throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
