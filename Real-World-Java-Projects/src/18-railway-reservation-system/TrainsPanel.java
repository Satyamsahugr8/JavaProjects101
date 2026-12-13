import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** The timetable: add, edit and withdraw services. */
public class TrainsPanel extends JPanel implements Refreshable {

    private final RailwayService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Number", "Name", "From", "To", "Departs", "Seats", "Fare"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField numberField = new JTextField(8);
    private final JTextField nameField = new JTextField(16);
    private final JTextField sourceField = new JTextField(12);
    private final JTextField destinationField = new JTextField(12);
    private final JTextField departsField = new JTextField(6);
    private final JTextField seatsField = new JTextField(5);
    private final JTextField fareField = new JTextField(8);

    public TrainsPanel(RailwayService service) {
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
        form.setBorder(BorderFactory.createTitledBorder("Train details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Number"), g);
        g.gridx = 1; form.add(numberField, g);
        g.gridx = 2; form.add(new JLabel("Name"), g);
        g.gridx = 3; form.add(nameField, g);
        g.gridx = 4; form.add(new JLabel("Departs"), g);
        g.gridx = 5; form.add(departsField, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("From"), g);
        g.gridx = 1; form.add(sourceField, g);
        g.gridx = 2; form.add(new JLabel("To"), g);
        g.gridx = 3; form.add(destinationField, g);

        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Seats"), g);
        g.gridx = 1; form.add(seatsField, g);
        g.gridx = 2; form.add(new JLabel("Fare"), g);
        g.gridx = 3; form.add(fareField, g);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton add = new JButton("Add train");
        add.addActionListener(e -> addTrain());
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> updateTrain());
        JButton delete = new JButton("Withdraw selected");
        delete.addActionListener(e -> removeTrain());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        g.gridx = 4; g.gridy = 2; g.gridwidth = 2;
        form.add(buttons, g);
        return form;
    }

    private void addTrain() {
        try {
            service.addTrain(buildTrain(0));
            clearForm();
            refresh();
        } catch (RailwayService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void updateTrain() {
        int id = selectedId();
        if (id < 0) { warn("Select a train in the table first."); return; }
        try {
            service.updateTrain(buildTrain(id));
            refresh();
        } catch (RailwayService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void removeTrain() {
        int id = selectedId();
        if (id < 0) { warn("Select a train in the table first."); return; }
        try {
            service.removeTrain(id);
            clearForm();
            refresh();
        } catch (RailwayService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private Train buildTrain(int id) throws RailwayService.RuleException {
        int seats;
        double fare;
        try {
            seats = Integer.parseInt(seatsField.getText().trim());
        } catch (NumberFormatException e) {
            throw new RailwayService.RuleException("Seats must be a whole number.");
        }
        try {
            fare = Double.parseDouble(fareField.getText().trim());
        } catch (NumberFormatException e) {
            throw new RailwayService.RuleException("The fare must be a number.");
        }
        return new Train(id, numberField.getText().trim(), nameField.getText().trim(),
                sourceField.getText().trim(), destinationField.getText().trim(),
                departsField.getText().trim(), seats, fare);
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (Integer) model.getValueAt(row, 0);
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        numberField.setText(String.valueOf(model.getValueAt(row, 1)));
        nameField.setText(String.valueOf(model.getValueAt(row, 2)));
        sourceField.setText(String.valueOf(model.getValueAt(row, 3)));
        destinationField.setText(String.valueOf(model.getValueAt(row, 4)));
        departsField.setText(String.valueOf(model.getValueAt(row, 5)));
        seatsField.setText(String.valueOf(model.getValueAt(row, 6)));
        fareField.setText(String.valueOf(model.getValueAt(row, 7)));
    }

    private void clearForm() {
        numberField.setText("");
        nameField.setText("");
        sourceField.setText("");
        destinationField.setText("");
        departsField.setText("");
        seatsField.setText("");
        fareField.setText("");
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
            for (Train t : service.allTrains())
                model.addRow(new Object[]{t.id(), t.number(), t.name(), t.source(),
                        t.destination(), t.departsAt(), t.totalSeats(), t.fare()});
        } catch (SQLException e) {
            error(e);
        }
    }
}
