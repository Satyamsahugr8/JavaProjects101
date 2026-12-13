import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

/** The enquiry counter: seats free on a chosen date, and how the money looks. */
public class DashboardPanel extends JPanel implements Refreshable {

    private final RailwayService service;
    private final JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
    private final JTextField dateField = new JTextField(10);
    private final DefaultTableModel availabilityModel = new DefaultTableModel(
            new Object[]{"Train", "Name", "Route", "Departs", "Seats left", "Fare"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel revenueModel = new DefaultTableModel(
            new Object[]{"Train", "Ticket revenue"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public DashboardPanel(RailwayService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        dateField.setText(LocalDate.now().plusDays(1).toString());

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.add(cards, BorderLayout.NORTH);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(new JLabel("Seats free on (yyyy-mm-dd):"));
        bar.add(dateField);
        JButton check = new JButton("Check");
        check.addActionListener(e -> refresh());
        bar.add(check);
        top.add(bar, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(1, 2, 14, 0));
        tables.add(titled("Availability", new JScrollPane(new JTable(availabilityModel))));
        tables.add(titled("Revenue by train", new JScrollPane(new JTable(revenueModel))));
        add(tables, BorderLayout.CENTER);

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
            cards.removeAll();
            cards.add(card("Trains", String.valueOf(service.trainCount())));
            cards.add(card("Seats booked", String.valueOf(service.seatsBooked())));
            cards.add(card("Ticket revenue", String.format("Rs %.0f", service.ticketRevenue())));
            cards.add(card("Refunds paid", String.format("Rs %.0f", service.refundsPaid())));
            cards.revalidate();
            cards.repaint();

            availabilityModel.setRowCount(0);
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            for (Availability a : service.availabilityOn(date)) {
                Train t = a.train();
                availabilityModel.addRow(new Object[]{t.number(), t.name(),
                        t.source() + " to " + t.destination(), t.departsAt(),
                        a.isFull() ? "FULL" : a.seatsLeft(),
                        String.format("Rs %.2f", t.fare())});
            }

            revenueModel.setRowCount(0);
            for (Map.Entry<String, Double> e : service.revenueByTrain().entrySet())
                revenueModel.addRow(new Object[]{e.getKey(), String.format("Rs %.2f", e.getValue())});

        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Enter the date as yyyy-mm-dd.",
                    "Not allowed", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException | RailwayService.RuleException ex) {
            JOptionPane.showMessageDialog(this, "Could not load the enquiry screen: "
                    + ex.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
