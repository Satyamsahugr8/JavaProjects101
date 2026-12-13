import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.YearMonth;

/** The payroll desk: preview a payslip, pay one person, or run the whole month. */
public class PayrollPanel extends JPanel implements Refreshable {

    private final PayrollService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Code", "Employee", "Department", "Basic", "HRA", "DA",
                         "PF", "Tax", "Net pay"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField monthField = new JTextField(8);
    private final JComboBox<Employee> employeeBox = new JComboBox<>();
    private final JLabel summary = new JLabel(" ");

    public PayrollPanel(PayrollService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        monthField.setText(YearMonth.now().toString());
        add(buildBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(new JLabel("Month (yyyy-mm):"));
        bar.add(monthField);
        JButton show = new JButton("Show payslips");
        show.addActionListener(e -> refresh());
        JButton run = new JButton("Run payroll for this month");
        run.addActionListener(e -> runPayroll());
        bar.add(show);
        bar.add(run);
        bar.add(summary);
        return bar;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("One employee at a time"));
        form.add(new JLabel("Employee"));
        form.add(employeeBox);
        JButton preview = new JButton("Preview payslip");
        preview.addActionListener(e -> preview());
        JButton generate = new JButton("Generate payslip");
        generate.addActionListener(e -> generate());
        JButton delete = new JButton("Delete selected payslip");
        delete.addActionListener(e -> deleteSelected());
        form.add(preview);
        form.add(generate);
        form.add(delete);
        return form;
    }

    private void runPayroll() {
        try {
            int generated = service.runPayroll(monthField.getText().trim());
            JOptionPane.showMessageDialog(this,
                    generated == 0 ? "Everybody has already been paid for this month."
                                   : generated + " payslip(s) generated in a single transaction.",
                    "Payroll run", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } catch (PayrollService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void preview() {
        Employee emp = (Employee) employeeBox.getSelectedItem();
        if (emp == null) { warn("Pick an employee first."); return; }
        try {
            Payslip p = service.preview(emp.id(), monthField.getText().trim());
            String text = String.format(
                    "%s (%s)%nMonth: %s%n%nBasic      Rs %10.2f%nHRA (20%%)  Rs %10.2f%n" +
                    "DA  (10%%)  Rs %10.2f%nGross      Rs %10.2f%n%nPF  (12%%) -Rs %10.2f%n" +
                    "Tax       -Rs %10.2f%n%nNet pay    Rs %10.2f",
                    emp.name(), emp.code(), monthField.getText().trim(),
                    p.basic(), p.hra(), p.da(), p.gross(), p.pf(), p.tax(), p.netPay());
            JOptionPane.showMessageDialog(this, text, "Payslip preview",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (PayrollService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void generate() {
        Employee emp = (Employee) employeeBox.getSelectedItem();
        if (emp == null) { warn("Pick an employee first."); return; }
        try {
            Payslip p = service.generate(emp.id(), monthField.getText().trim());
            JOptionPane.showMessageDialog(this,
                    String.format("Payslip saved. Net pay Rs %.2f", p.netPay()),
                    "Payslip generated", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } catch (PayrollService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Select a payslip in the table first."); return; }
        try {
            service.deletePayslip((Integer) model.getValueAt(row, 0));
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
            Employee previous = (Employee) employeeBox.getSelectedItem();
            employeeBox.removeAllItems();
            for (Employee e : service.allEmployees()) employeeBox.addItem(e);
            if (previous != null)
                for (int i = 0; i < employeeBox.getItemCount(); i++)
                    if (employeeBox.getItemAt(i).id() == previous.id())
                        employeeBox.setSelectedIndex(i);

            String month = monthField.getText().trim();
            model.setRowCount(0);
            for (Payslip p : service.payslipsFor(month))
                model.addRow(new Object[]{p.id(), p.empCode(), p.empName(), p.departmentName(),
                        String.format("%.2f", p.basic()), String.format("%.2f", p.hra()),
                        String.format("%.2f", p.da()), String.format("%.2f", p.pf()),
                        String.format("%.2f", p.tax()), String.format("%.2f", p.netPay())});
            summary.setText(String.format("   %d paid, total Rs %.2f",
                    service.paidCount(month), service.monthlyCost(month)));
        } catch (SQLException e) {
            error(e);
        }
    }
}
