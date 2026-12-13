import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Live numbers straight out of SQL: counts, revenue, and today's schedule. */
public class DashboardPanel extends JPanel implements Refreshable {

    private final HospitalService service;
    private final JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
    private final DefaultTableModel todayModel = new DefaultTableModel(
            new Object[]{"Slot", "Patient", "Doctor", "Specialty", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel revenueModel = new DefaultTableModel(
            new Object[]{"Specialty", "Revenue earned"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public DashboardPanel(HospitalService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(cards, BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(1, 2, 14, 0));
        tables.add(titled("Today's appointments", new JScrollPane(new JTable(todayModel))));
        tables.add(titled("Revenue by specialty (completed visits)",
                new JScrollPane(new JTable(revenueModel))));
        add(tables, BorderLayout.CENTER);

        JButton reload = new JButton("Reload from database");
        reload.addActionListener(e -> refresh());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(reload);
        add(south, BorderLayout.SOUTH);

        refresh();
    }

    private JPanel titled(String title, JComponent inner) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    private JPanel card(String label, String value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 226, 235)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel v = new JLabel(value);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 24f));
        JLabel l = new JLabel(label);
        l.setForeground(new Color(110, 110, 120));
        p.add(v, BorderLayout.CENTER);
        p.add(l, BorderLayout.SOUTH);
        return p;
    }

    @Override
    public void refresh() {
        try {
            Map<String, Integer> counts = service.appointmentCounts();
            int scheduled = counts.getOrDefault(Appointment.SCHEDULED, 0);

            cards.removeAll();
            cards.add(card("Patients", String.valueOf(service.patientCount())));
            cards.add(card("Doctors", String.valueOf(service.doctorCount())));
            cards.add(card("Scheduled visits", String.valueOf(scheduled)));
            cards.add(card("Revenue earned", String.format("Rs %.0f", service.totalRevenue())));
            cards.revalidate();
            cards.repaint();

            todayModel.setRowCount(0);
            List<Appointment> today = service.appointmentsOn(LocalDate.now());
            for (Appointment a : today)
                todayModel.addRow(new Object[]{a.getSlot(), a.getPatientName(),
                        a.getDoctorName(), a.getSpecialty(), a.getStatus()});

            revenueModel.setRowCount(0);
            for (Map.Entry<String, Double> e : service.revenueBySpecialty().entrySet())
                revenueModel.addRow(new Object[]{e.getKey(), String.format("Rs %.2f", e.getValue())});

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load the dashboard: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
