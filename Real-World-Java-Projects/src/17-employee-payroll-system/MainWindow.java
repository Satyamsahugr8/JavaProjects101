import javax.swing.*;
import java.awt.*;

/** The application shell: overview, staff, departments and the payroll desk. */
public class MainWindow extends JFrame {

    private final PayrollService service = new PayrollService();
    private final JTabbedPane tabs = new JTabbedPane();

    public MainWindow() {
        setTitle("ByteMart Employee Payroll System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 660);
        setMinimumSize(new Dimension(920, 560));
        setLocationRelativeTo(null);

        tabs.addTab("Overview", new DashboardPanel(service));
        tabs.addTab("Employees", new EmployeesPanel(service));
        tabs.addTab("Departments", new DepartmentsPanel(service));
        tabs.addTab("Payroll", new PayrollPanel(service));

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
                "ByteMart Employee Payroll System\n\n" +
                "Swing user interface, a service layer that computes every payslip\n" +
                "and runs the month as one transaction, DAO classes holding the SQL,\n" +
                "and an embedded H2 database.\n\nDatabase: " + Db.location(),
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
