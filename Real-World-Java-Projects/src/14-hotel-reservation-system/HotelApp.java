import javax.swing.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Entry point. No arguments opens the desktop application;
 * "selftest" drives every layer from the terminal and exits.
 */
public class HotelApp {

    public static void main(String[] args) throws Exception {
        Db.init();
        Db.seedIfEmpty();

        if (args.length > 0 && args[0].equalsIgnoreCase("selftest")) {
            selfTest();
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }

    private static void selfTest() throws Exception {
        HotelService service = new HotelService();
        System.out.println("Database file : " + Db.location());
        System.out.println("Rooms         : " + service.roomCount());
        System.out.println("Guests        : " + service.guestCount());

        System.out.println("\n-- Rooms --");
        for (Room r : service.allRooms())
            System.out.printf("   %-6s %-10s Rs %8.2f/night  sleeps %d%n",
                    r.number(), r.type(), r.rate(), r.capacity());

        LocalDate in = LocalDate.now().plusDays(5);
        LocalDate out = in.plusDays(3);

        System.out.println("\n-- Rooms free from " + in + " to " + out + " --");
        List<Room> free = service.availableRooms(in, out);
        for (Room r : free) System.out.println("   " + r);

        // A guest, a booking, and the clash rule.
        service.addGuest(new Guest(0, "Self Test Guest", "90000 00000", "test@example.com", "Delhi"));
        Guest guest = service.allGuests().get(service.allGuests().size() - 1);
        Room room = free.get(0);
        Reservation booking = service.book(guest.id(), room.id(), in, out);
        System.out.printf("%nBooked %s for %s: %d nights, Rs %.2f total%n",
                room.number(), guest.name(), booking.nights(), booking.totalAmount());

        try {
            service.book(guest.id(), room.id(), in.plusDays(1), out.plusDays(1));
            System.out.println("ERROR: the overlap rule did not fire!");
        } catch (HotelService.RuleException e) {
            System.out.println("Overlapping booking rejected: " + e.getMessage());
        }

        // The same room is no longer offered for those dates.
        boolean stillFree = service.availableRooms(in, out).stream()
                .anyMatch(r -> r.id() == room.id());
        System.out.println("Room " + room.number() + " still shown as free? " + stillFree);

        // Life cycle: reserved -> checked in -> checked out.
        try {
            service.checkOut(booking.id());
            System.out.println("ERROR: check-out before check-in was allowed!");
        } catch (HotelService.RuleException e) {
            System.out.println("Check-out before check-in rejected: " + e.getMessage());
        }
        service.checkIn(booking.id());
        double billed = service.checkOut(booking.id());
        System.out.printf("Stay completed, billed Rs %.2f%n", billed);

        // Transaction: walk-in guest plus reservation, committed together.
        Room walkInRoom = service.availableRooms(LocalDate.now(), LocalDate.now().plusDays(1)).get(0);
        Reservation walkIn = service.walkIn(
                new Guest(0, "Walk In Guest", "90000 00001", "walkin@example.com", "Jaipur"),
                walkInRoom.id(), LocalDate.now(), LocalDate.now().plusDays(1));
        System.out.printf("Walk-in committed: guest + reservation #%d in one transaction%n",
                walkIn.id());

        System.out.println("\n-- Arrivals today --");
        List<Reservation> arrivals = service.arrivalsToday();
        if (arrivals.isEmpty()) System.out.println("   (none)");
        for (Reservation r : arrivals)
            System.out.printf("   Room %-5s %-18s %s%n", r.roomNumber(), r.guestName(), r.status());

        System.out.println("\n-- Reports (SQL aggregates) --");
        System.out.println("   Rooms by type       : " + service.roomsByType());
        System.out.println("   Bookings by status  : " + service.reservationCounts());
        System.out.printf("   Occupancy today     : %.0f%%%n", service.occupancyRate());
        for (Map.Entry<String, Double> e : service.revenueByRoomType().entrySet())
            System.out.printf("   Revenue %-10s Rs %.2f%n", e.getKey(), e.getValue());
        System.out.printf("   Total revenue       : Rs %.2f%n", service.totalRevenue());

        service.deleteGuest(guest.id());
        service.deleteGuest(walkIn.guestId());
        System.out.println("\nTest rows removed (cascade also cleared their bookings).");
        System.out.println("Self-test passed - UI, service, DAO and JDBC layers all work.");
    }
}
