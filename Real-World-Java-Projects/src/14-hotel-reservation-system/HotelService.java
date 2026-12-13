import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * The rules of the hotel. The UI calls these methods; it never writes SQL itself.
 */
public class HotelService {

    private final RoomDao rooms = new RoomDao();
    private final GuestDao guests = new GuestDao();
    private final ReservationDao reservations = new ReservationDao();

    public static class RuleException extends Exception {
        public RuleException(String message) { super(message); }
    }

    // --- rooms ------------------------------------------------------------

    public List<Room> allRooms() throws SQLException { return rooms.findAll(); }

    public List<Room> availableRooms(LocalDate in, LocalDate out) throws SQLException, RuleException {
        checkDates(in, out);
        return rooms.findAvailable(in, out);
    }

    public void addRoom(Room r) throws SQLException, RuleException {
        if (r.number() == null || r.number().isBlank())
            throw new RuleException("A room needs a number.");
        if (r.rate() <= 0) throw new RuleException("The nightly rate must be more than zero.");
        if (r.capacity() <= 0) throw new RuleException("Capacity must be at least one guest.");
        try {
            rooms.insert(r);
        } catch (SQLException e) {
            throw new RuleException("Room " + r.number() + " already exists.");
        }
    }

    public void updateRoom(Room r) throws SQLException, RuleException {
        if (r.rate() <= 0) throw new RuleException("The nightly rate must be more than zero.");
        rooms.update(r);
    }

    public void deleteRoom(int id) throws SQLException, RuleException {
        if (!rooms.delete(id))
            throw new RuleException("This room has bookings on file and cannot be removed.");
    }

    // --- guests -----------------------------------------------------------

    public List<Guest> allGuests() throws SQLException { return guests.findAll(); }

    public List<Guest> searchGuests(String term) throws SQLException {
        return (term == null || term.isBlank()) ? guests.findAll() : guests.search(term);
    }

    public void addGuest(Guest g) throws SQLException, RuleException {
        if (g.name() == null || g.name().isBlank()) throw new RuleException("A guest needs a name.");
        guests.insert(g);
    }

    public void updateGuest(Guest g) throws SQLException, RuleException {
        if (g.name() == null || g.name().isBlank()) throw new RuleException("A guest needs a name.");
        guests.update(g);
    }

    public void deleteGuest(int id) throws SQLException { guests.delete(id); }

    // --- reservations -----------------------------------------------------

    public List<Reservation> allReservations() throws SQLException { return reservations.findAll(); }

    public List<Reservation> arrivalsToday() throws SQLException {
        return reservations.arrivingOn(LocalDate.now());
    }

    /**
     * Books a room for a date range. The nightly rate is copied at booking time and the
     * total is nights x rate, so a later price change never rewrites an old booking.
     */
    public Reservation book(int guestId, int roomId, LocalDate in, LocalDate out)
            throws SQLException, RuleException {
        checkDates(in, out);
        if (in.isBefore(LocalDate.now()))
            throw new RuleException("Check-in cannot be in the past.");
        if (reservations.clashes(roomId, in, out))
            throw new RuleException("That room is already booked for part of those dates.");

        Room room = rooms.findById(roomId);
        if (room == null) throw new RuleException("That room no longer exists.");

        long nights = java.time.temporal.ChronoUnit.DAYS.between(in, out);
        Reservation v = new Reservation(0, guestId, roomId, in, out, Reservation.RESERVED,
                room.rate(), room.rate() * nights, null, null, null);
        int id = reservations.insert(v);
        return reservations.findById(id);
    }

    /** Only a booking that is still merely reserved can be checked in. */
    public void checkIn(int reservationId) throws SQLException, RuleException {
        Reservation v = reservations.findById(reservationId);
        if (v == null) throw new RuleException("That booking no longer exists.");
        if (!Reservation.RESERVED.equals(v.status()))
            throw new RuleException("Only a reserved booking can be checked in - this one is "
                    + v.status().toLowerCase().replace('_', ' ') + ".");
        reservations.updateStatus(reservationId, Reservation.CHECKED_IN);
    }

    /** Checking out is what turns a booking into revenue. */
    public double checkOut(int reservationId) throws SQLException, RuleException {
        Reservation v = reservations.findById(reservationId);
        if (v == null) throw new RuleException("That booking no longer exists.");
        if (!Reservation.CHECKED_IN.equals(v.status()))
            throw new RuleException("Only a guest who has checked in can check out.");
        reservations.updateStatus(reservationId, Reservation.CHECKED_OUT);
        return v.totalAmount();
    }

    public void cancel(int reservationId) throws SQLException, RuleException {
        Reservation v = reservations.findById(reservationId);
        if (v == null) throw new RuleException("That booking no longer exists.");
        if (Reservation.CHECKED_OUT.equals(v.status()))
            throw new RuleException("A finished stay cannot be cancelled.");
        reservations.updateStatus(reservationId, Reservation.CANCELLED);
    }

    /**
     * A guest who turns up without a booking: the guest record and the reservation
     * are written in one transaction, and the guest is checked in immediately.
     */
    public Reservation walkIn(Guest g, int roomId, LocalDate in, LocalDate out)
            throws SQLException, RuleException {
        checkDates(in, out);
        if (reservations.clashes(roomId, in, out))
            throw new RuleException("That room is already booked for part of those dates.");
        Room room = rooms.findById(roomId);
        if (room == null) throw new RuleException("That room no longer exists.");

        long nights = java.time.temporal.ChronoUnit.DAYS.between(in, out);
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try {
                int guestId = guests.insert(c, g);
                Reservation v = new Reservation(0, guestId, roomId, in, out, Reservation.CHECKED_IN,
                        room.rate(), room.rate() * nights, null, null, null);
                int id = reservations.insert(c, v);
                c.commit();
                return reservations.findById(id);
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // --- reports ----------------------------------------------------------

    public int roomCount() throws SQLException { return rooms.count(); }

    public int guestCount() throws SQLException { return guests.count(); }

    public int occupiedToday() throws SQLException {
        return reservations.occupiedOn(LocalDate.now());
    }

    public double occupancyRate() throws SQLException {
        int total = rooms.count();
        return total == 0 ? 0 : (occupiedToday() * 100.0) / total;
    }

    public Map<String, Double> revenueByRoomType() throws SQLException {
        return reservations.revenueByRoomType();
    }

    public Map<String, Integer> reservationCounts() throws SQLException {
        return reservations.countByStatus();
    }

    public Map<String, Integer> roomsByType() throws SQLException { return rooms.countByType(); }

    public double totalRevenue() throws SQLException { return reservations.totalRevenue(); }

    private void checkDates(LocalDate in, LocalDate out) throws RuleException {
        if (in == null || out == null) throw new RuleException("Both dates are needed.");
        if (!out.isAfter(in)) throw new RuleException("Check-out must be after check-in.");
    }
}
