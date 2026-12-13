import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/** The doctor roster: add, edit and remove staff, with fees the bookings will use. */
public class DoctorsPanel extends JPanel implements Refreshable {

    private final HospitalService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Specialty", "Fee", "Phone"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField nameField = new JTextField(16);
    private final JTextField specialtyField = new JTextField(14);
    private final JTextField feeField = new JTextField(7);
    private final JTextField phoneField = new JTextField(14);

    public DoctorsPanel(HospitalService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Doctor details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Name"), g);
        g.gridx = 1; form.add(nameField, g);
        g.gridx = 2; form.add(new JLabel("Specialty"), g);
        g.gridx = 3; form.add(specialtyField, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Fee (Rs)"), g);
        g.gridx = 1; form.add(feeField, g);
        g.gridx = 2; form.add(new JLabel("Phone"), g);
        g.gridx = 3; form.add(phoneField, g);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton add = new JButton("Add doctor");
        add.addActionListener(e -> addDoctor());
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> updateDoctor());
        JButton delete = new JButton("Delete selected");
        delete.addActionListener(e -> deleteDoctor());
        JButton clear = new JButton("Clear form");
        clear.addActionListener(e -> clearForm());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 4;
        form.add(buttons, g);
        return form;
    }

    private void addDoctor() {
        try {
            Doctor d = new Doctor();
            d.setName(nameField.getText().trim());
            d.setSpecialty(specialtyField.getText().trim());
            d.setFee(parseFee());
            d.setPhone(phoneField.getText().trim());
            service.addDoctor(d);
            clearForm();
            refresh();
        } catch (HospitalService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void updateDoctor() {
        int id = selectedId();
        if (id < 0) { warn("Select a doctor in the table first."); return; }
        try {
            Doctor d = new Doctor();
            d.setId(id);
            d.setName(nameField.getText().trim());
            d.setSpecialty(specialtyField.getText().trim());
            d.setFee(parseFee());
            d.setPhone(phoneField.getText().trim());
            service.updateDoctor(d);
            refresh();
        } catch (HospitalService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void deleteDoctor() {
        int id = selectedId();
        if (id < 0) { warn("Select a doctor in the table first."); return; }
        try {
            service.deleteDoctor(id);
            clearForm();
            refresh();
        } catch (HospitalService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private double parseFee() throws HospitalService.RuleException {
        try {
            return Double.parseDouble(feeField.getText().trim());
        } catch (NumberFormatException e) {
            throw new HospitalService.RuleException("Fee must be a number, for example 750.");
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (Integer) model.getValueAt(row, 0);
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        specialtyField.setText(String.valueOf(model.getValueAt(row, 2)));
        feeField.setText(String.valueOf(model.getValueAt(row, 3)));
        phoneField.setText(String.valueOf(model.getValueAt(row, 4)));
    }

    private void clearForm() {
        nameField.setText("");
        specialtyField.setText("");
        feeField.setText("");
        phoneField.setText("");
        table.clearSelection();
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
            List<Doctor> rows = service.allDoctors();
            model.setRowCount(0);
            for (Doctor d : rows)
                model.addRow(new Object[]{d.getId(), d.getName(), d.getSpecialty(),
                        d.getFee(), d.getPhone()});
        } catch (SQLException e) {
            error(e);
        }
    }
}
