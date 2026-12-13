import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

/** Book a stay, then move it through check-in, check-out or cancellation. */
public class ReservationsPanel extends JPanel implements Refreshable {

    private final HotelService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Room", "Type", "Guest", "Check-in", "Check-out",
                         "Nights", "Status", "Total"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JComboBox<Guest> guestBox = new JComboBox<>();
    private final JComboBox<Room> roomBox = new JComboBox<>();
    private final JTextField inField = new JTextField(10);
    private final JTextField outField = new JTextField(10);
    private final JLabel quote = new JLabel(" ");

    public ReservationsPanel(HotelService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        add(buildActionBar(), BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        inField.setText(LocalDate.now().toString());
        outField.setText(LocalDate.now().plusDays(2).toString());
        add(buildBookingForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildActionBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton checkIn = new JButton("Check in");
        checkIn.addActionListener(e -> checkIn());
        JButton checkOut = new JButton("Check out");
        checkOut.addActionListener(e -> checkOut());
        JButton cancel = new JButton("Cancel booking");
        cancel.addActionListener(e -> cancel());
        JButton reload = new JButton("Reload");
        reload.addActionListener(e -> refresh());
        bar.add(new JLabel("Selected booking:"));
        bar.add(checkIn);
        bar.add(checkOut);
        bar.add(cancel);
        bar.add(reload);
        return bar;
    }

    private JPanel buildBookingForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("New booking"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Guest"), g);
        g.gridx = 1; form.add(guestBox, g);
        g.gridx = 2; form.add(new JLabel("Room"), g);
        g.gridx = 3; form.add(roomBox, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Check-in (yyyy-mm-dd)"), g);
        g.gridx = 1; form.add(inField, g);
        g.gridx = 2; form.add(new JLabel("Check-out"), g);
        g.gridx = 3; form.add(outField, g);

        JButton available = new JButton("Show free rooms for these dates");
        available.addActionListener(e -> loadAvailableRooms());
        JButton book = new JButton("Book");
        book.addActionListener(e -> book());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(available);
        buttons.add(book);
        buttons.add(quote);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 4;
        form.add(buttons, g);
        return form;
    }

    private void loadAvailableRooms() {
        try {
            LocalDate in = LocalDate.parse(inField.getText().trim());
            LocalDate out = LocalDate.parse(outField.getText().trim());
            roomBox.removeAllItems();
            for (Room r : service.availableRooms(in, out)) roomBox.addItem(r);
            long nights = java.time.temporal.ChronoUnit.DAYS.between(in, out);
            quote.setText(roomBox.getItemCount() + " room(s) free for " + nights + " night(s)");
        } catch (HotelService.RuleException e) {
            warn(e.getMessage());
        } catch (java.time.format.DateTimeParseException e) {
            warn("Enter dates as yyyy-mm-dd.");
        } catch (Exception e) {
            error(e);
        }
    }

    private void book() {
        Guest guest = (Guest) guestBox.getSelectedItem();
        Room room = (Room) roomBox.getSelectedItem();
        if (guest == null || room == null) { warn("Pick a guest and a room first."); return; }
        try {
            LocalDate in = LocalDate.parse(inField.getText().trim());
            LocalDate out = LocalDate.parse(outField.getText().trim());
            Reservation v = service.book(guest.id(), room.id(), in, out);
            quote.setText(String.format("Booked: %d nights, Rs %.2f", v.nights(), v.totalAmount()));
            refresh();
        } catch (HotelService.RuleException e) {
            warn(e.getMessage());
        } catch (java.time.format.DateTimeParseException e) {
            warn("Enter dates as yyyy-mm-dd.");
        } catch (Exception e) {
            error(e);
        }
    }

    private void checkIn() {
        int id = selectedId();
        if (id < 0) { warn("Select a booking in the table first."); return; }
        try {
            service.checkIn(id);
            refresh();
        } catch (HotelService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void checkOut() {
        int id = selectedId();
        if (id < 0) { warn("Select a booking in the table first."); return; }
        try {
            double billed = service.checkOut(id);
            JOptionPane.showMessageDialog(this, String.format("Checked out. Amount billed: Rs %.2f", billed),
                    "Bill", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } catch (HotelService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void cancel() {
        int id = selectedId();
        if (id < 0) { warn("Select a booking in the table first."); return; }
        try {
            service.cancel(id);
            refresh();
        } catch (HotelService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (Integer) model.getValueAt(row, 0);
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
            guestBox.removeAllItems();
            for (Guest g : service.allGuests()) guestBox.addItem(g);
            roomBox.removeAllItems();
            for (Room r : service.allRooms()) roomBox.addItem(r);

            model.setRowCount(0);
            for (Reservation v : service.allReservations())
                model.addRow(new Object[]{v.id(), v.roomNumber(), v.roomType(), v.guestName(),
                        v.checkIn(), v.checkOut(), v.nights(), v.status(),
                        String.format("Rs %.2f", v.totalAmount())});
        } catch (SQLException e) {
            error(e);
        }
    }
}
