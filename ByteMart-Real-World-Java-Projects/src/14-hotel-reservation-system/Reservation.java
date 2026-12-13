import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A booking. The guest name, room number and type come from the DAO's join,
 * so the table can show them without a second trip to the database.
 */
public record Reservation(int id, int guestId, int roomId, LocalDate checkIn, LocalDate checkOut,
                          String status, double nightlyRate, double totalAmount,
                          String guestName, String roomNumber, String roomType) {

    public static final String RESERVED = "RESERVED";
    public static final String CHECKED_IN = "CHECKED_IN";
    public static final String CHECKED_OUT = "CHECKED_OUT";
    public static final String CANCELLED = "CANCELLED";

    public long nights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }
}
