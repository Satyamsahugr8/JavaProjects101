import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.Map;

/** The front desk view: occupancy, arrivals due today, and revenue by room type. */
public class DashboardPanel extends JPanel implements Refreshable {

    private final HotelService service;
    private final JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
    private final DefaultTableModel arrivalsModel = new DefaultTableModel(
            new Object[]{"Room", "Guest", "Nights", "Status", "Amount"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel revenueModel = new DefaultTableModel(
            new Object[]{"Room type", "Revenue from completed stays"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public DashboardPanel(HotelService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(cards, BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(1, 2, 14, 0));
        tables.add(titled("Arrivals today", new JScrollPane(new JTable(arrivalsModel))));
        tables.add(titled("Revenue by room type", new JScrollPane(new JTable(revenueModel))));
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
            cards.removeAll();
            cards.add(card("Rooms", String.valueOf(service.roomCount())));
            cards.add(card("Occupied now", String.valueOf(service.occupiedToday())));
            cards.add(card("Occupancy", String.format("%.0f%%", service.occupancyRate())));
            cards.add(card("Revenue earned", String.format("Rs %.0f", service.totalRevenue())));
            cards.revalidate();
            cards.repaint();

            arrivalsModel.setRowCount(0);
            for (Reservation r : service.arrivalsToday())
                arrivalsModel.addRow(new Object[]{r.roomNumber(), r.guestName(), r.nights(),
                        r.status(), String.format("Rs %.2f", r.totalAmount())});

            revenueModel.setRowCount(0);
            for (Map.Entry<String, Double> e : service.revenueByRoomType().entrySet())
                revenueModel.addRow(new Object[]{e.getKey(), String.format("Rs %.2f", e.getValue())});

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load the dashboard: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
