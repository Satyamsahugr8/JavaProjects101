import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** The guest register: search, add, edit and remove. */
public class GuestsPanel extends JPanel implements Refreshable {

    private final HotelService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Phone", "Email", "City"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(14);
    private final JTextField nameField = new JTextField(16);
    private final JTextField phoneField = new JTextField(13);
    private final JTextField emailField = new JTextField(18);
    private final JTextField cityField = new JTextField(12);

    public GuestsPanel(HotelService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(new JLabel("Search name or city:"));
        bar.add(searchField);
        JButton search = new JButton("Search");
        search.addActionListener(e -> load(searchField.getText()));
        JButton showAll = new JButton("Show all");
        showAll.addActionListener(e -> { searchField.setText(""); load(""); });
        bar.add(search);
        bar.add(showAll);
        add(bar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Guest details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Name"), g);
        g.gridx = 1; form.add(nameField, g);
        g.gridx = 2; form.add(new JLabel("Phone"), g);
        g.gridx = 3; form.add(phoneField, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Email"), g);
        g.gridx = 1; form.add(emailField, g);
        g.gridx = 2; form.add(new JLabel("City"), g);
        g.gridx = 3; form.add(cityField, g);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton add = new JButton("Add guest");
        add.addActionListener(e -> addGuest());
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> updateGuest());
        JButton delete = new JButton("Delete selected");
        delete.addActionListener(e -> deleteGuest());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 4;
        form.add(buttons, g);
        return form;
    }

    private void addGuest() {
        try {
            service.addGuest(new Guest(0, nameField.getText().trim(), phoneField.getText().trim(),
                    emailField.getText().trim(), cityField.getText().trim()));
            clearForm();
            refresh();
        } catch (HotelService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void updateGuest() {
        int id = selectedId();
        if (id < 0) { warn("Select a guest in the table first."); return; }
        try {
            service.updateGuest(new Guest(id, nameField.getText().trim(), phoneField.getText().trim(),
                    emailField.getText().trim(), cityField.getText().trim()));
            refresh();
        } catch (HotelService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void deleteGuest() {
        int id = selectedId();
        if (id < 0) { warn("Select a guest in the table first."); return; }
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete this guest and all of their bookings?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            service.deleteGuest(id);
            clearForm();
            refresh();
        } catch (Exception e) {
            error(e);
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
        phoneField.setText(String.valueOf(model.getValueAt(row, 2)));
        emailField.setText(String.valueOf(model.getValueAt(row, 3)));
        cityField.setText(String.valueOf(model.getValueAt(row, 4)));
    }

    private void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        cityField.setText("");
        table.clearSelection();
    }

    private void load(String term) {
        try {
            model.setRowCount(0);
            for (Guest g : service.searchGuests(term))
                model.addRow(new Object[]{g.id(), g.name(), g.phone(), g.email(), g.city()});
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
