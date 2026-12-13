import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** The booking window: seat a party on one PNR, look a PNR up, or cancel it. */
public class BookingsPanel extends JPanel implements Refreshable {

    private final RailwayService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"PNR", "Train", "Passenger", "Age", "Date", "Seat",
                         "Status", "Fare", "Refund"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JComboBox<Train> trainBox = new JComboBox<>();
    private final JTextField dateField = new JTextField(10);
    private final JTextArea partyArea = new JTextArea(3, 30);
    private final JTextField pnrField = new JTextField(12);

    public BookingsPanel(RailwayService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        dateField.setText(LocalDate.now().plusDays(1).toString());
        partyArea.setText("Amit Sharma, 34, Male\nNeha Sharma, 31, Female");

        add(buildPnrBar(), BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildBookingForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildPnrBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(new JLabel("PNR:"));
        bar.add(pnrField);
        JButton find = new JButton("Look up");
        find.addActionListener(e -> lookUp());
        JButton cancel = new JButton("Cancel this PNR");
        cancel.addActionListener(e -> cancel());
        JButton all = new JButton("Show all bookings");
        all.addActionListener(e -> refresh());
        bar.add(find);
        bar.add(cancel);
        bar.add(all);
        return bar;
    }

    private JPanel buildBookingForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder(
                "New reservation (one line per passenger: name, age, gender)"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Train"), g);
        g.gridx = 1; form.add(trainBox, g);
        g.gridx = 2; form.add(new JLabel("Travel date"), g);
        g.gridx = 3; form.add(dateField, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Passengers"), g);
        g.gridx = 1; g.gridwidth = 3;
        form.add(new JScrollPane(partyArea), g);
        g.gridwidth = 1;

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton seats = new JButton("Seats free on this date");
        seats.addActionListener(e -> showSeatsLeft());
        JButton book = new JButton("Book the party");
        book.addActionListener(e -> book());
        buttons.add(seats);
        buttons.add(book);

        g.gridx = 1; g.gridy = 2; g.gridwidth = 3;
        form.add(buttons, g);
        return form;
    }

    private List<Passenger> readParty() throws RailwayService.RuleException {
        List<Passenger> party = new ArrayList<>();
        for (String line : partyArea.getText().split("\n")) {
            if (line.isBlank()) continue;
            String[] parts = line.split(",");
            if (parts.length < 2)
                throw new RailwayService.RuleException(
                        "Each line needs at least a name and an age, separated by commas.");
            try {
                party.add(new Passenger(parts[0].trim(), Integer.parseInt(parts[1].trim()),
                        parts.length > 2 ? parts[2].trim() : ""));
            } catch (NumberFormatException e) {
                throw new RailwayService.RuleException("Age must be a whole number on every line.");
            }
        }
        return party;
    }

    private void book() {
        Train train = (Train) trainBox.getSelectedItem();
        if (train == null) { warn("Pick a train first."); return; }
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            List<Passenger> party = readParty();
            String pnr = service.book(train.id(), date, party);
            pnrField.setText(pnr);
            JOptionPane.showMessageDialog(this,
                    "Reservation confirmed.\n\nPNR: " + pnr + "\nPassengers: " + party.size(),
                    "Booked", JOptionPane.INFORMATION_MESSAGE);
            lookUp();
        } catch (RailwayService.RuleException e) {
            warn(e.getMessage());
        } catch (java.time.format.DateTimeParseException e) {
            warn("Enter the travel date as yyyy-mm-dd.");
        } catch (Exception e) {
            error(e);
        }
    }

    private void showSeatsLeft() {
        Train train = (Train) trainBox.getSelectedItem();
        if (train == null) { warn("Pick a train first."); return; }
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            for (Availability a : service.availabilityOn(date))
                if (a.train().id() == train.id()) {
                    JOptionPane.showMessageDialog(this,
                            a.seatsLeft() + " of " + train.totalSeats() + " seats free on "
                                    + train.number() + " for " + date,
                            "Availability", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
        } catch (RailwayService.RuleException e) {
            warn(e.getMessage());
        } catch (java.time.format.DateTimeParseException e) {
            warn("Enter the travel date as yyyy-mm-dd.");
        } catch (Exception e) {
            error(e);
        }
    }

    private void lookUp() {
        try {
            List<Booking> found = service.findPnr(pnrField.getText());
            model.setRowCount(0);
            for (Booking b : found) addRow(b);
        } catch (RailwayService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void cancel() {
        String pnr = pnrField.getText().trim();
        if (pnr.isEmpty()) { warn("Enter the PNR to cancel."); return; }
        int ok = JOptionPane.showConfirmDialog(this,
                "Cancel every seat held under " + pnr + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            double refund = service.cancelPnr(pnr);
            JOptionPane.showMessageDialog(this, String.format("Cancelled. Refund: Rs %.2f", refund),
                    "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            lookUp();
        } catch (RailwayService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void addRow(Booking b) {
        model.addRow(new Object[]{b.pnr(), b.trainNumber() + " " + b.trainName(),
                b.passengerName(), b.age(), b.travelDate(), b.seatNo(), b.status(),
                String.format("Rs %.2f", b.fare()),
                b.refund() == null ? "-" : String.format("Rs %.2f", b.refund())});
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
            Train previous = (Train) trainBox.getSelectedItem();
            trainBox.removeAllItems();
            for (Train t : service.allTrains()) trainBox.addItem(t);
            if (previous != null)
                for (int i = 0; i < trainBox.getItemCount(); i++)
                    if (trainBox.getItemAt(i).id() == previous.id()) trainBox.setSelectedIndex(i);

            model.setRowCount(0);
            for (Booking b : service.allBookings()) addRow(b);
        } catch (SQLException e) {
            error(e);
        }
    }
}
