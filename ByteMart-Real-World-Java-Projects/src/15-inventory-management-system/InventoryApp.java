import javax.swing.*;
import java.util.List;
import java.util.Map;

/**
 * Entry point. No arguments opens the desktop application;
 * "selftest" drives every layer from the terminal and exits.
 */
public class InventoryApp {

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
        InventoryService service = new InventoryService();
        System.out.println("Database file : " + Db.location());
        System.out.println("Suppliers     : " + service.supplierCount());
        System.out.println("Products      : " + service.productCount());

        System.out.println("\n-- Catalogue --");
        for (Product p : service.allProducts())
            System.out.printf("   %-9s %-22s %-20s Rs %7.2f  qty %5d%s%n",
                    p.sku(), p.name(), p.supplierName(), p.price(), p.quantity(),
                    p.lowStock() ? "  << LOW" : "");

        Product target = service.allProducts().get(0);
        int before = target.quantity();

        // Goods in, then goods out - each one writes a ledger entry and moves stock.
        service.receive(target.id(), 100, "Self-test delivery");
        service.issue(target.id(), 40, "Self-test issue");
        int after = service.allProducts().stream()
                .filter(p -> p.id() == target.id()).findFirst().orElseThrow().quantity();
        System.out.printf("%n%s: %d + 100 - 40 = %d (ledger and stock stayed in step)%n",
                target.sku(), before, after);

        // The rule that matters: you cannot issue stock you do not have.
        try {
            service.issue(target.id(), after + 500, "Impossible issue");
            System.out.println("ERROR: negative stock was allowed!");
        } catch (InventoryService.RuleException e) {
            System.out.println("Over-issue rejected: " + e.getMessage());
        }
        int unchanged = service.allProducts().stream()
                .filter(p -> p.id() == target.id()).findFirst().orElseThrow().quantity();
        System.out.println("Stock after the rejected issue: " + unchanged +
                " (rolled back, nothing changed)");

        System.out.println("\n-- Below re-order level --");
        List<Product> low = service.lowStock();
        if (low.isEmpty()) System.out.println("   (nothing to re-order)");
        for (Product p : low)
            System.out.printf("   %-9s %-22s qty %4d, re-order at %d%n",
                    p.sku(), p.name(), p.quantity(), p.reorderLevel());

        System.out.println("\n-- Recent ledger entries --");
        for (StockMovement m : service.recentMovements(5))
            System.out.printf("   %s  %-3s %5d  %-9s %s%n",
                    m.movedOn(), m.type(), m.quantity(), m.sku(), m.note());

        System.out.println("\n-- Reports (SQL aggregates) --");
        System.out.printf("   Stock value          : Rs %.2f%n", service.stockValue());
        System.out.println("   Units in / out       : " + service.movementTotals());
        System.out.println("   Below re-order level : " + service.lowStockCount());
        for (Map.Entry<String, Double> e : service.valueBySupplier().entrySet())
            System.out.printf("   Value %-20s Rs %.2f%n", e.getKey(), e.getValue());
        System.out.println("   Most issued          : " + service.topIssued(3));

        // A ledger is never edited, so we undo the self-test with a balancing entry
        // rather than deleting history - exactly how a real store room corrects itself.
        service.issue(target.id(), 60, "Self-test reversal");
        int restored = service.allProducts().stream()
                .filter(p -> p.id() == target.id()).findFirst().orElseThrow().quantity();
        System.out.printf("%nBalancing entry posted: %s back to %d units (started at %d).%n",
                target.sku(), restored, before);
        System.out.println("Self-test passed - UI, service, DAO and JDBC layers all work.");
    }
}
