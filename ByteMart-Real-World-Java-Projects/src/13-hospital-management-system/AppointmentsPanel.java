import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Book visits and move them through their life cycle: scheduled, completed, cancelled. */
public class AppointmentsPanel extends JPanel implements Refreshable {

    private static final String[] SLOTS = {
        "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
        "12:00", "15:00", "15:30", "16:00", "16:30", "17:00"
    };

    private final HospitalService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Date", "Slot", "Patient", "Doctor", "Specialty", "Status", "Fee"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JComboBox<Patient> patientBox = new JComboBox<>();
    private final JComboBox<Doctor> doctorBox = new JComboBox<>();
    private final JComboBox<String> slotBox = new JComboBox<>(SLOTS);
    private final JTextField dateField = new JTextField(10);
    private final JTextField notesField = new JTextField(18);

    public AppointmentsPanel(HospitalService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildBookingForm(), BorderLayout.SOUTH);
        add(buildActionBar(), BorderLayout.NORTH);

        dateField.setText(LocalDate.now().plusDays(1).toString());
        refresh();
    }

    private JPanel buildActionBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton complete = new JButton("Mark completed");
        complete.addActionListener(e -> changeStatus(true));
        JButton cancel = new JButton("Cancel appointment");
        cancel.addActionListener(e -> changeStatus(false));
        JButton reload = new JButton("Reload");
        reload.addActionListener(e -> refresh());
        bar.add(new JLabel("Selected appointment:"));
        bar.add(complete);
        bar.add(cancel);
        bar.add(reload);
        return bar;
    }

    private JPanel buildBookingForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Book a new appointment"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Patient"), g);
        g.gridx = 1; form.add(patientBox, g);
        g.gridx = 2; form.add(new JLabel("Doctor"), g);
        g.gridx = 3; form.add(doctorBox, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Date (yyyy-mm-dd)"), g);
        g.gridx = 1; form.add(dateField, g);
        g.gridx = 2; form.add(new JLabel("Slot"), g);
        g.gridx = 3; form.add(slotBox, g);

        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Notes"), g);
        g.gridx = 1; g.gridwidth = 2; form.add(notesField, g);
        g.gridwidth = 1;

        JButton book = new JButton("Book appointment");
        book.addActionListener(e -> book());
        g.gridx = 3; form.add(book, g);
        return form;
    }

    private void book() {
        Patient patient = (Patient) patientBox.getSelectedItem();
        Doctor doctor = (Doctor) doctorBox.getSelectedItem();
        if (patient == null || doctor == null) {
            warn("Add at least one patient and one doctor first.");
            return;
        }
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            service.book(patient.getId(), doctor.getId(), date,
                    (String) slotBox.getSelectedItem(), notesField.getText().trim());
            notesField.setText("");
            refresh();
        } catch (HospitalService.RuleException e) {
            warn(e.getMessage());
        } catch (java.time.format.DateTimeParseException e) {
            warn("Enter the date as yyyy-mm-dd, for example " + LocalDate.now().plusDays(1) + ".");
        } catch (Exception e) {
            error(e);
        }
    }

    private void changeStatus(boolean complete) {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Select an appointment in the table first."); return; }
        int id = (Integer) model.getValueAt(row, 0);
        try {
            if (complete) service.complete(id);
            else service.cancel(id);
            refresh();
        } catch (Exception e) {
            error(e);
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Not allowed", JOptionPane.WARNING_MESSAGE);
    }

    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void refresh() {
        try {
            // Reload the pick-lists so newly added people show up straight away.
            Patient selectedPatient = (Patient) patientBox.getSelectedItem();
            Doctor selectedDoctor = (Doctor) doctorBox.getSelectedItem();
            patientBox.removeAllItems();
            for (Patient p : service.allPatients()) patientBox.addItem(p);
            doctorBox.removeAllItems();
            for (Doctor d : service.allDoctors()) doctorBox.addItem(d);
            if (selectedPatient != null)
                for (int i = 0; i < patientBox.getItemCount(); i++)
                    if (patientBox.getItemAt(i).getId() == selectedPatient.getId())
                        patientBox.setSelectedIndex(i);
            if (selectedDoctor != null)
                for (int i = 0; i < doctorBox.getItemCount(); i++)
                    if (doctorBox.getItemAt(i).getId() == selectedDoctor.getId())
                        doctorBox.setSelectedIndex(i);

            List<Appointment> rows = service.allAppointments();
            model.setRowCount(0);
            for (Appointment a : rows)
                model.addRow(new Object[]{a.getId(), a.getDate(), a.getSlot(), a.getPatientName(),
                        a.getDoctorName(), a.getSpecialty(), a.getStatus(),
                        String.format("Rs %.2f", a.getFee())});
        } catch (SQLException e) {
            error(e);
        }
    }
}
