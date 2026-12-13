import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** The room list: add, edit and retire rooms, and see what is free on given dates. */
public class RoomsPanel extends JPanel implements Refreshable {

    private final HotelService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Room", "Type", "Rate", "Sleeps"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField numberField = new JTextField(8);
    private final JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"Standard", "Deluxe", "Suite"});
    private final JTextField rateField = new JTextField(8);
    private final JTextField capacityField = new JTextField(4);
    private final JTextField fromField = new JTextField(10);
    private final JTextField toField = new JTextField(10);

    public RoomsPanel(HotelService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        add(buildAvailabilityBar(), BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildAvailabilityBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        fromField.setText(java.time.LocalDate.now().toString());
        toField.setText(java.time.LocalDate.now().plusDays(2).toString());
        JButton check = new JButton("Show only free rooms");
        check.addActionListener(e -> showAvailable());
        JButton all = new JButton("Show all rooms");
        all.addActionListener(e -> refresh());
        bar.add(new JLabel("Free between"));
        bar.add(fromField);
        bar.add(new JLabel("and"));
        bar.add(toField);
        bar.add(check);
        bar.add(all);
        return bar;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Room details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Room number"), g);
        g.gridx = 1; form.add(numberField, g);
        g.gridx = 2; form.add(new JLabel("Type"), g);
        g.gridx = 3; form.add(typeBox, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Rate per night"), g);
        g.gridx = 1; form.add(rateField, g);
        g.gridx = 2; form.add(new JLabel("Sleeps"), g);
        g.gridx = 3; form.add(capacityField, g);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton add = new JButton("Add room");
        add.addActionListener(e -> addRoom());
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> updateRoom());
        JButton delete = new JButton("Delete selected");
        delete.addActionListener(e -> deleteRoom());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 4;
        form.add(buttons, g);
        return form;
    }

    private void addRoom() {
        try {
            service.addRoom(new Room(0, numberField.getText().trim(),
                    (String) typeBox.getSelectedItem(), parseDouble(rateField, "rate"),
                    parseInt(capacityField, "capacity")));
            clearForm();
            refresh();
        } catch (HotelService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void updateRoom() {
        int id = selectedId();
        if (id < 0) { warn("Select a room in the table first."); return; }
        try {
            service.updateRoom(new Room(id, numberField.getText().trim(),
                    (String) typeBox.getSelectedItem(), parseDouble(rateField, "rate"),
                    parseInt(capacityField, "capacity")));
            refresh();
        } catch (HotelService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void deleteRoom() {
        int id = selectedId();
        if (id < 0) { warn("Select a room in the table first."); return; }
        try {
            service.deleteRoom(id);
            clearForm();
            refresh();
        } catch (HotelService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void showAvailable() {
        try {
            java.time.LocalDate from = java.time.LocalDate.parse(fromField.getText().trim());
            java.time.LocalDate to = java.time.LocalDate.parse(toField.getText().trim());
            model.setRowCount(0);
            for (Room r : service.availableRooms(from, to))
                model.addRow(new Object[]{r.id(), r.number(), r.type(), r.rate(), r.capacity()});
        } catch (HotelService.RuleException e) {
            warn(e.getMessage());
        } catch (java.time.format.DateTimeParseException e) {
            warn("Enter dates as yyyy-mm-dd.");
        } catch (Exception e) {
            error(e);
        }
    }

    private double parseDouble(JTextField f, String what) throws HotelService.RuleException {
        try {
            return Double.parseDouble(f.getText().trim());
        } catch (NumberFormatException e) {
            throw new HotelService.RuleException("The " + what + " must be a number.");
        }
    }

    private int parseInt(JTextField f, String what) throws HotelService.RuleException {
        try {
            return Integer.parseInt(f.getText().trim());
        } catch (NumberFormatException e) {
            throw new HotelService.RuleException("The " + what + " must be a whole number.");
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (Integer) model.getValueAt(row, 0);
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        numberField.setText(String.valueOf(model.getValueAt(row, 1)));
        typeBox.setSelectedItem(String.valueOf(model.getValueAt(row, 2)));
        rateField.setText(String.valueOf(model.getValueAt(row, 3)));
        capacityField.setText(String.valueOf(model.getValueAt(row, 4)));
    }

    private void clearForm() {
        numberField.setText("");
        rateField.setText("");
        capacityField.setText("");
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
            model.setRowCount(0);
            for (Room r : service.allRooms())
                model.addRow(new Object[]{r.id(), r.number(), r.type(), r.rate(), r.capacity()});
        } catch (SQLException e) {
            error(e);
        }
    }
}
