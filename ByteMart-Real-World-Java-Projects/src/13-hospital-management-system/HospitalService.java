import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * The business layer. The UI never touches SQL - it calls these methods, and the
 * rules about what is and is not allowed live here, in one place.
 */
public class HospitalService {

    private final PatientDao patients = new PatientDao();
    private final DoctorDao doctors = new DoctorDao();
    private final AppointmentDao appointments = new AppointmentDao();

    /** Raised when a request breaks a hospital rule (as opposed to a database failure). */
    public static class RuleException extends Exception {
        public RuleException(String message) { super(message); }
    }

    // --- patients ---------------------------------------------------------

    public List<Patient> allPatients() throws SQLException { return patients.findAll(); }

    public List<Patient> searchPatients(String term) throws SQLException {
        return (term == null || term.isBlank()) ? patients.findAll() : patients.search(term);
    }

    public void registerPatient(Patient p) throws SQLException, RuleException {
        if (p.getName() == null || p.getName().isBlank())
            throw new RuleException("A patient needs a name.");
        if (p.getAge() < 0 || p.getAge() > 120)
            throw new RuleException("Age must be between 0 and 120.");
        patients.insert(p);
    }

    public void updatePatient(Patient p) throws SQLException, RuleException {
        if (p.getName() == null || p.getName().isBlank())
            throw new RuleException("A patient needs a name.");
        patients.update(p);
    }

    public void deletePatient(int id) throws SQLException { patients.delete(id); }

    // --- doctors ----------------------------------------------------------

    public List<Doctor> allDoctors() throws SQLException { return doctors.findAll(); }

    public void addDoctor(Doctor d) throws SQLException, RuleException {
        if (d.getName() == null || d.getName().isBlank())
            throw new RuleException("A doctor needs a name.");
        if (d.getFee() <= 0)
            throw new RuleException("Consultation fee must be greater than zero.");
        doctors.insert(d);
    }

    public void updateDoctor(Doctor d) throws SQLException, RuleException {
        if (d.getFee() <= 0) throw new RuleException("Consultation fee must be greater than zero.");
        doctors.update(d);
    }

    /** Doctors with appointments on file cannot be removed - history must stay intact. */
    public void deleteDoctor(int id) throws SQLException, RuleException {
        if (!doctors.delete(id))
            throw new RuleException("This doctor has appointments on file and cannot be deleted.");
    }

    // --- appointments -----------------------------------------------------

    public List<Appointment> allAppointments() throws SQLException { return appointments.findAll(); }

    public List<Appointment> appointmentsOn(LocalDate date) throws SQLException {
        return appointments.findByDate(date);
    }

    public List<Appointment> appointmentsFor(int patientId) throws SQLException {
        return appointments.findByPatient(patientId);
    }

    /**
     * Books a visit. The fee is copied from the doctor at booking time, so later
     * fee changes never rewrite old bills - and one doctor cannot be double-booked.
     */
    public Appointment book(int patientId, int doctorId, LocalDate date, String slot, String notes)
            throws SQLException, RuleException {
        if (date.isBefore(LocalDate.now()))
            throw new RuleException("Appointments cannot be booked in the past.");
        if (appointments.slotTaken(doctorId, date, slot))
            throw new RuleException("That doctor is already booked at " + slot + " on " + date + ".");

        Doctor doctor = doctors.findById(doctorId);
        if (doctor == null) throw new RuleException("That doctor no longer exists.");

        Appointment a = new Appointment();
        a.setPatientId(patientId);
        a.setDoctorId(doctorId);
        a.setDate(date);
        a.setSlot(slot);
        a.setStatus(Appointment.SCHEDULED);
        a.setFee(doctor.getFee());
        a.setNotes(notes);
        appointments.insert(a);
        return a;
    }

    public void complete(int appointmentId) throws SQLException {
        appointments.updateStatus(appointmentId, Appointment.COMPLETED);
    }

    public void cancel(int appointmentId) throws SQLException {
        appointments.updateStatus(appointmentId, Appointment.CANCELLED);
    }

    /**
     * Registers a walk-in patient and books their first visit as one unit of work:
     * if the booking fails, the patient row is rolled back too.
     */
    public Appointment admitWalkIn(Patient p, int doctorId, LocalDate date, String slot)
            throws SQLException, RuleException {
        if (appointments.slotTaken(doctorId, date, slot))
            throw new RuleException("That doctor is already booked at " + slot + " on " + date + ".");
        Doctor doctor = doctors.findById(doctorId);
        if (doctor == null) throw new RuleException("That doctor no longer exists.");

        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);                     // start the transaction
            try {
                patients.insert(c, p);
                Appointment a = new Appointment();
                a.setPatientId(p.getId());
                a.setDoctorId(doctorId);
                a.setDate(date);
                a.setSlot(slot);
                a.setStatus(Appointment.SCHEDULED);
                a.setFee(doctor.getFee());
                a.setNotes("Walk-in");
                appointments.insert(c, a);
                c.commit();                             // both rows, or neither
                return a;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // --- reports ----------------------------------------------------------

    public double billFor(int patientId) throws SQLException {
        double total = 0;
        for (Appointment a : appointments.findByPatient(patientId))
            if (Appointment.COMPLETED.equals(a.getStatus())) total += a.getFee();
        return total;
    }

    public Map<String, Double> revenueBySpecialty() throws SQLException {
        return appointments.revenueBySpecialty();
    }

    public Map<String, Integer> appointmentCounts() throws SQLException {
        return appointments.countByStatus();
    }

    public double totalRevenue() throws SQLException { return appointments.totalRevenue(); }

    public int patientCount() throws SQLException { return patients.count(); }

    public int doctorCount() throws SQLException { return doctors.count(); }
}
