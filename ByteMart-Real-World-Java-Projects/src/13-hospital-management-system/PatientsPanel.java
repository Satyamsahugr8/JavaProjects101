import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/** Register, edit, search and remove patients - every button writes to the database. */
public class PatientsPanel extends JPanel implements Refreshable {

    private final HospitalService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Age", "Gender", "Phone", "Ailment", "Registered"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(16);
    private final JTextField nameField = new JTextField(16);
    private final JTextField ageField = new JTextField(5);
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Female", "Male", "Other"});
    private final JTextField phoneField = new JTextField(14);
    private final JTextField ailmentField = new JTextField(18);

    public PatientsPanel(HospitalService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        add(buildSearchBar(), BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(new JLabel("Search name or ailment:"));
        bar.add(searchField);
        JButton search = new JButton("Search");
        search.addActionListener(e -> load(searchField.getText()));
        JButton showAll = new JButton("Show all");
        showAll.addActionListener(e -> { searchField.setText(""); load(""); });
        JButton bill = new JButton("Show bill for selected");
        bill.addActionListener(e -> showBill());
        bar.add(search);
        bar.add(showAll);
        bar.add(bill);
        return bar;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Patient details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Name"), g);
        g.gridx = 1; form.add(nameField, g);
        g.gridx = 2; form.add(new JLabel("Age"), g);
        g.gridx = 3; form.add(ageField, g);
        g.gridx = 4; form.add(new JLabel("Gender"), g);
        g.gridx = 5; form.add(genderBox, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Phone"), g);
        g.gridx = 1; form.add(phoneField, g);
        g.gridx = 2; form.add(new JLabel("Ailment"), g);
        g.gridx = 3; g.gridwidth = 3; form.add(ailmentField, g);
        g.gridwidth = 1;

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton add = new JButton("Register patient");
        add.addActionListener(e -> addPatient());
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> updatePatient());
        JButton delete = new JButton("Delete selected");
        delete.addActionListener(e -> deletePatient());
        JButton clear = new JButton("Clear form");
        clear.addActionListener(e -> clearForm());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 6;
        form.add(buttons, g);
        return form;
    }

    // --- actions ----------------------------------------------------------

    private void addPatient() {
        try {
            Patient p = new Patient();
            p.setName(nameField.getText().trim());
            p.setAge(parseAge());
            p.setGender((String) genderBox.getSelectedItem());
            p.setPhone(phoneField.getText().trim());
            p.setAilment(ailmentField.getText().trim());
            service.registerPatient(p);
            clearForm();
            refresh();
        } catch (HospitalService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void updatePatient() {
        int id = selectedId();
        if (id < 0) { warn("Select a patient in the table first."); return; }
        try {
            Patient p = new Patient();
            p.setId(id);
            p.setName(nameField.getText().trim());
            p.setAge(parseAge());
            p.setGender((String) genderBox.getSelectedItem());
            p.setPhone(phoneField.getText().trim());
            p.setAilment(ailmentField.getText().trim());
            service.updatePatient(p);
            refresh();
        } catch (HospitalService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void deletePatient() {
        int id = selectedId();
        if (id < 0) { warn("Select a patient in the table first."); return; }
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete this patient and all of their appointments?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            service.deletePatient(id);
            clearForm();
            refresh();
        } catch (Exception e) {
            error(e);
        }
    }

    private void showBill() {
        int id = selectedId();
        if (id < 0) { warn("Select a patient in the table first."); return; }
        try {
            StringBuilder sb = new StringBuilder();
            for (Appointment a : service.appointmentsFor(id))
                sb.append(String.format("%s  %-18s %-12s Rs %.2f%n",
                        a.getDate(), a.getDoctorName(), a.getStatus(), a.getFee()));
            sb.append(String.format("%nTotal payable (completed visits): Rs %.2f", service.billFor(id)));
            JOptionPane.showMessageDialog(this, sb.toString(), "Bill", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            error(e);
        }
    }

    private int parseAge() throws HospitalService.RuleException {
        try {
            return Integer.parseInt(ageField.getText().trim());
        } catch (NumberFormatException e) {
            throw new HospitalService.RuleException("Age must be a whole number.");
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
        ageField.setText(String.valueOf(model.getValueAt(row, 2)));
        genderBox.setSelectedItem(String.valueOf(model.getValueAt(row, 3)));
        phoneField.setText(String.valueOf(model.getValueAt(row, 4)));
        ailmentField.setText(String.valueOf(model.getValueAt(row, 5)));
    }

    private void clearForm() {
        nameField.setText("");
        ageField.setText("");
        phoneField.setText("");
        ailmentField.setText("");
        table.clearSelection();
    }

    private void load(String term) {
        try {
            List<Patient> rows = service.searchPatients(term);
            model.setRowCount(0);
            for (Patient p : rows)
                model.addRow(new Object[]{p.getId(), p.getName(), p.getAge(), p.getGender(),
                        p.getPhone(), p.getAilment(), p.getRegisteredOn()});
        } catch (SQLException e) {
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
    public void refresh() { load(searchField.getText()); }
}
