import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * One seat, for one passenger, on one date. Several bookings can share a PNR,
 * which is how a family travelling together is held as a single reservation.
 */
public record Booking(int id, String pnr, int trainId, String passengerName, int age, String gender,
                      LocalDate travelDate, int seatNo, String status, double fare, Double refund,
                      LocalDate bookedOn, String trainNumber, String trainName) {

    public static final String CONFIRMED = "CONFIRMED";
    public static final String CANCELLED = "CANCELLED";

    /**
     * The cancellation policy: the later you cancel, the less comes back.
     * Kept here so the fee is defined in exactly one place.
     */
    public static double refundFor(double fare, LocalDate travelDate, LocalDate today) {
        long daysAhead = ChronoUnit.DAYS.between(today, travelDate);
        double rate;
        if (daysAhead >= 7) rate = 0.90;
        else if (daysAhead >= 2) rate = 0.50;
        else rate = 0.25;
        return Math.round(fare * rate * 100.0) / 100.0;
    }
}
