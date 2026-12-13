import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The booking rules: seats are finite, a party travels together or not at all,
 * and what comes back on a cancellation depends on how late it is.
 */
public class RailwayService {

    private final TrainDao trains = new TrainDao();
    private final BookingDao bookings = new BookingDao();
    private final Random random = new Random();

    public static class RuleException extends Exception {
        public RuleException(String message) { super(message); }
    }

    // --- trains -----------------------------------------------------------

    public List<Train> allTrains() throws SQLException { return trains.findAll(); }

    public List<Availability> availabilityOn(LocalDate date) throws SQLException, RuleException {
        if (date == null) throw new RuleException("Pick a travel date.");
        return trains.availabilityOn(date);
    }

    public void addTrain(Train t) throws SQLException, RuleException {
        validate(t);
        try {
            trains.insert(t);
        } catch (SQLException e) {
            throw new RuleException("Train number " + t.number() + " is already on the timetable.");
        }
    }

    public void updateTrain(Train t) throws SQLException, RuleException {
        validate(t);
        trains.update(t);
    }

    public void removeTrain(int id) throws SQLException, RuleException {
        if (!trains.delete(id))
            throw new RuleException("Passengers are booked on this train, so it cannot be removed.");
    }

    private void validate(Train t) throws RuleException {
        if (t.number() == null || t.number().isBlank())
            throw new RuleException("A train needs a number.");
        if (t.name() == null || t.name().isBlank())
            throw new RuleException("A train needs a name.");
        if (t.totalSeats() <= 0) throw new RuleException("A train needs at least one seat.");
        if (t.fare() <= 0) throw new RuleException("The fare must be more than zero.");
    }

    // --- booking ----------------------------------------------------------

    public List<Booking> allBookings() throws SQLException { return bookings.findAll(); }

    public List<Booking> findPnr(String pnr) throws SQLException, RuleException {
        if (pnr == null || pnr.isBlank()) throw new RuleException("Enter a PNR to look up.");
        List<Booking> found = bookings.findByPnr(pnr.trim().toUpperCase());
        if (found.isEmpty()) throw new RuleException("No reservation found for " + pnr.trim() + ".");
        return found;
    }

    public List<Booking> chart(int trainId, LocalDate date) throws SQLException {
        return bookings.findByTrip(trainId, date);
    }

    /**
     * Books a whole party on one PNR inside a single transaction. Seats are handed
     * out from the lowest free number; if the train runs out halfway through, the
     * entire reservation is rolled back rather than splitting the group up.
     */
    public String book(int trainId, LocalDate date, List<Passenger> party)
            throws SQLException, RuleException {
        if (party == null || party.isEmpty())
            throw new RuleException("Add at least one passenger.");
        if (date == null || date.isBefore(LocalDate.now()))
            throw new RuleException("Travel dates in the past cannot be booked.");
        for (Passenger p : party) {
            if (p.name() == null || p.name().isBlank())
                throw new RuleException("Every passenger needs a name.");
            if (p.age() <= 0 || p.age() > 120)
                throw new RuleException("Age must be between 1 and 120.");
        }

        Train train = trains.findById(trainId);
        if (train == null) throw new RuleException("That train is no longer on the timetable.");

        String pnr = nextPnr();
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try {
                List<Integer> taken = bookings.takenSeats(c, trainId, date);
                List<Integer> free = freeSeats(train.totalSeats(), taken, party.size());
                if (free.size() < party.size())
                    throw new RuleException("Only " + free.size() + " seat(s) left on " +
                            train.number() + " for " + date + " - cannot seat " +
                            party.size() + " passenger(s).");

                for (int i = 0; i < party.size(); i++)
                    bookings.insert(c, pnr, trainId, party.get(i), date, free.get(i), train.fare());

                c.commit();
                return pnr;
            } catch (SQLException | RuleException e) {
                c.rollback();          // nobody is left half booked
                throw e;
            }
        }
    }

    /** Cancels every seat on a PNR together and returns the total refund. */
    public double cancelPnr(String pnr) throws SQLException, RuleException {
        List<Booking> party = findPnr(pnr);
        double total = 0;
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try {
                for (Booking b : party) {
                    if (!Booking.CONFIRMED.equals(b.status())) continue;
                    double refund = Booking.refundFor(b.fare(), b.travelDate(), LocalDate.now());
                    bookings.cancel(c, b.id(), refund);
                    total += refund;
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
        if (total == 0) throw new RuleException("That reservation is already cancelled.");
        return Math.round(total * 100.0) / 100.0;
    }

    /** Seats are numbered from one; cancellations free their number up again. */
    private List<Integer> freeSeats(int totalSeats, List<Integer> taken, int wanted) {
        List<Integer> free = new ArrayList<>();
        for (int seat = 1; seat <= totalSeats && free.size() < wanted; seat++)
            if (!taken.contains(seat)) free.add(seat);
        return free;
    }

    private String nextPnr() throws SQLException {
        while (true) {
            String candidate = "PNR" + (10000000 + random.nextInt(89999999));
            if (!bookings.pnrExists(candidate)) return candidate;
        }
    }

    void removeReservation(String pnr) throws SQLException { bookings.deleteByPnr(pnr); }

    // --- reports ----------------------------------------------------------

    public int trainCount() throws SQLException { return trains.count(); }

    public int seatsBooked() throws SQLException { return bookings.confirmedCount(); }

    public double ticketRevenue() throws SQLException { return bookings.ticketRevenue(); }

    public double refundsPaid() throws SQLException { return bookings.refundsPaid(); }

    public Map<String, Double> revenueByTrain() throws SQLException {
        return bookings.revenueByTrain();
    }

    public Map<String, Integer> bookingCounts() throws SQLException {
        return bookings.countByStatus();
    }
}
