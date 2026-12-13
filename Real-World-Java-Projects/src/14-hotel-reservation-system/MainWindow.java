import javax.swing.*;
import java.awt.*;

/** The application shell: front desk, rooms, guests and bookings, one tab each. */
public class MainWindow extends JFrame {

    private final HotelService service = new HotelService();
    private final JTabbedPane tabs = new JTabbedPane();

    public MainWindow() {
        setTitle("ByteMart Hotel Reservation System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 660);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        tabs.addTab("Front desk", new DashboardPanel(service));
        tabs.addTab("Rooms", new RoomsPanel(service));
        tabs.addTab("Guests", new GuestsPanel(service));
        tabs.addTab("Reservations", new ReservationsPanel(service));

        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            if (selected instanceof Refreshable r) r.refresh();
        });

        setJMenuBar(buildMenuBar());
        add(tabs, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        JMenuItem refresh = new JMenuItem("Refresh current tab");
        refresh.addActionListener(e -> {
            if (tabs.getSelectedComponent() instanceof Refreshable r) r.refresh();
        });
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        file.add(refresh);
        file.addSeparator();
        file.add(exit);

        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "ByteMart Hotel Reservation System\n\n" +
                "Swing user interface, a service layer holding the booking rules,\n" +
                "DAO classes holding the SQL, and an embedded H2 database.\n\n" +
                "Database: " + Db.location(),
                "About", JOptionPane.INFORMATION_MESSAGE));
        help.add(about);

        bar.add(file);
        bar.add(help);
        return bar;
    }

    private JComponent buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
        JLabel left = new JLabel("Connected to embedded H2 database");
        JLabel right = new JLabel(Db.location());
        right.setForeground(new Color(110, 110, 120));
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }
}
