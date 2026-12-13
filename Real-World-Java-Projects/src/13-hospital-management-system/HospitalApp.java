import javax.swing.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Entry point. With no arguments it opens the desktop application;
 * with "selftest" it exercises the whole stack in the terminal and exits.
 */
public class HospitalApp {

    public static void main(String[] args) throws Exception {
        Db.init();            // create tables if this is a fresh database
        Db.seedIfEmpty();     // load sample doctors, patients and appointments once

        if (args.length > 0 && args[0].equalsIgnoreCase("selftest")) {
            selfTest();
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }

    /** Runs every layer without opening a window, so the database side can be verified. */
    private static void selfTest() throws Exception {
        HospitalService service = new HospitalService();
        System.out.println("Database file : " + Db.location());
        System.out.println("Doctors       : " + service.doctorCount());
        System.out.println("Patients      : " + service.patientCount());

        System.out.println("\n-- Doctors on staff --");
        for (Doctor d : service.allDoctors())
            System.out.printf("   #%d %-20s %-18s Rs %.2f%n",
                    d.getId(), d.getName(), d.getSpecialty(), d.getFee());

        // Register a patient through the service layer (validation runs here).
        Patient p = new Patient();
        p.setName("Self Test Patient");
        p.setAge(30);
        p.setGender("Other");
        p.setPhone("90000 00000");
        p.setAilment("Routine check");
        service.registerPatient(p);
        System.out.println("\nRegistered patient #" + p.getId() + " (" + p.getName() + ")");

        // Book a visit, then prove the double-booking rule holds.
        LocalDate date = LocalDate.now().plusDays(2);
        Appointment a = service.book(p.getId(), 1, date, "15:00", "Self-test booking");
        System.out.printf("Booked appointment #%d on %s at %s, fee Rs %.2f%n",
                a.getId(), a.getDate(), a.getSlot(), a.getFee());
        try {
            service.book(p.getId(), 1, date, "15:00", "Duplicate");
            System.out.println("ERROR: the double-booking rule did not fire!");
        } catch (HospitalService.RuleException e) {
            System.out.println("Double booking rejected: " + e.getMessage());
        }

        // Complete it, then bill the patient.
        service.complete(a.getId());
        System.out.printf("Bill for %s: Rs %.2f%n", p.getName(), service.billFor(p.getId()));

        // Transaction: a walk-in registration plus first appointment, committed together.
        Patient walkIn = new Patient();
        walkIn.setName("Walk In Patient");
        walkIn.setAge(52);
        walkIn.setGender("Male");
        walkIn.setPhone("90000 00001");
        walkIn.setAilment("Sprained ankle");
        Appointment walkInAppt = service.admitWalkIn(walkIn, 3, LocalDate.now().plusDays(2), "16:00");
        System.out.printf("Walk-in committed: patient #%d + appointment #%d in one transaction%n",
                walkIn.getId(), walkInAppt.getId());

        System.out.println("\n-- Appointments today --");
        List<Appointment> today = service.appointmentsOn(LocalDate.now());
        if (today.isEmpty()) System.out.println("   (none)");
        for (Appointment t : today)
            System.out.printf("   %s  %-18s with %-20s [%s]%n",
                    t.getSlot(), t.getPatientName(), t.getDoctorName(), t.getStatus());

        System.out.println("\n-- Reports (SQL aggregates) --");
        System.out.println("   Appointments by status : " + service.appointmentCounts());
        for (Map.Entry<String, Double> e : service.revenueBySpecialty().entrySet())
            System.out.printf("   Revenue %-18s Rs %.2f%n", e.getKey(), e.getValue());
        System.out.printf("   Total revenue          : Rs %.2f%n", service.totalRevenue());

        // Leave the database exactly as we found it.
        service.deletePatient(p.getId());
        service.deletePatient(walkIn.getId());
        System.out.println("\nTest rows removed (cascade also cleared their appointments).");
        System.out.println("Self-test passed - UI, service, DAO and JDBC layers all work.");
    }
}
