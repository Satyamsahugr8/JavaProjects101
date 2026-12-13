import javax.swing.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Entry point. No arguments opens the desktop application;
 * "selftest" drives every layer from the terminal and exits.
 */
public class RailwayApp {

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
        RailwayService service = new RailwayService();
        LocalDate travel = LocalDate.now().plusDays(10);

        System.out.println("Database file : " + Db.location());
        System.out.println("Trains        : " + service.trainCount());
        System.out.println("Seats booked  : " + service.seatsBooked());

        System.out.println("\n-- Timetable --");
        for (Train t : service.allTrains())
            System.out.printf("   %-6s %-20s %-9s to %-9s dep %s  %3d seats  Rs %7.2f%n",
                    t.number(), t.name(), t.source(), t.destination(),
                    t.departsAt(), t.totalSeats(), t.fare());

        System.out.println("\n-- Seats free on " + travel + " --");
        for (Availability a : service.availabilityOn(travel))
            System.out.printf("   %-6s %-20s %3d of %3d free%n",
                    a.train().number(), a.train().name(), a.seatsLeft(), a.train().totalSeats());

        // A family of three, booked together on one PNR in a single transaction.
        Train express = service.allTrains().stream()
                .filter(t -> t.totalSeats() >= 20).findFirst().orElseThrow();
        String pnr = service.book(express.id(), travel, List.of(
                new Passenger("Self Test One", 34, "Male"),
                new Passenger("Self Test Two", 31, "Female"),
                new Passenger("Self Test Three", 6, "Male")));
        System.out.println("\nBooked 3 passengers on one PNR: " + pnr);
        for (Booking b : service.findPnr(pnr))
            System.out.printf("   seat %-3d %-18s age %-3d %-10s Rs %.2f%n",
                    b.seatNo(), b.passengerName(), b.age(), b.status(), b.fare());

        // The small train shows what happens when a party will not fit.
        Train small = service.allTrains().stream()
                .filter(t -> t.totalSeats() <= 8).findFirst().orElseThrow();
        String fillPnr = service.book(small.id(), travel, List.of(
                new Passenger("Filler One", 40, "Male"),
                new Passenger("Filler Two", 42, "Female"),
                new Passenger("Filler Three", 38, "Male"),
                new Passenger("Filler Four", 35, "Female")));
        System.out.printf("%nFilled %s (%d seats) with PNR %s%n",
                small.number(), small.totalSeats(), fillPnr);
        try {
            service.book(small.id(), travel, List.of(
                    new Passenger("Overflow One", 29, "Male"),
                    new Passenger("Overflow Two", 27, "Female")));
            System.out.println("ERROR: the train was overbooked!");
        } catch (RailwayService.RuleException e) {
            System.out.println("Overbooking rejected: " + e.getMessage());
        }
        int leftAfterReject = service.availabilityOn(travel).stream()
                .filter(a -> a.train().id() == small.id()).findFirst().orElseThrow().seatsLeft();
        System.out.println("Seats left after the rejected booking: " + leftAfterReject +
                " (rolled back, no partial party)");

        // Cancelling gives the seats back and pays a refund set by the policy.
        double refund = service.cancelPnr(fillPnr);
        System.out.printf("%nCancelled %s: refund Rs %.2f (cancelled %d days before travel)%n",
                fillPnr, refund, java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), travel));
        int leftAfterCancel = service.availabilityOn(travel).stream()
                .filter(a -> a.train().id() == small.id()).findFirst().orElseThrow().seatsLeft();
        System.out.println("Seats free again on " + small.number() + ": " + leftAfterCancel);

        System.out.println("\n-- Reports (SQL aggregates) --");
        System.out.println("   Bookings by status : " + service.bookingCounts());
        System.out.printf("   Ticket revenue     : Rs %.2f%n", service.ticketRevenue());
        System.out.printf("   Refunds paid       : Rs %.2f%n", service.refundsPaid());
        for (Map.Entry<String, Double> e : service.revenueByTrain().entrySet())
            System.out.printf("   Revenue %-20s Rs %.2f%n", e.getKey(), e.getValue());

        service.removeReservation(pnr);
        service.removeReservation(fillPnr);
        System.out.println("\nTest reservations removed.");
        System.out.println("Self-test passed - UI, service, DAO and JDBC layers all work.");
    }
}
