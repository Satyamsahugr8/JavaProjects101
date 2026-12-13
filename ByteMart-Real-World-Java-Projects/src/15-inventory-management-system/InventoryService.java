import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * The rules of the store room. The important one: stock can never go negative,
 * and a movement plus the stock update it causes always happen together.
 */
public class InventoryService {

    private final SupplierDao suppliers = new SupplierDao();
    private final ProductDao products = new ProductDao();
    private final MovementDao movements = new MovementDao();

    public static class RuleException extends Exception {
        public RuleException(String message) { super(message); }
    }

    // --- suppliers --------------------------------------------------------

    public List<Supplier> allSuppliers() throws SQLException { return suppliers.findAll(); }

    public void addSupplier(Supplier s) throws SQLException, RuleException {
        if (s.name() == null || s.name().isBlank())
            throw new RuleException("A supplier needs a name.");
        suppliers.insert(s);
    }

    public void updateSupplier(Supplier s) throws SQLException, RuleException {
        if (s.name() == null || s.name().isBlank())
            throw new RuleException("A supplier needs a name.");
        suppliers.update(s);
    }

    public void deleteSupplier(int id) throws SQLException, RuleException {
        if (!suppliers.delete(id))
            throw new RuleException("This supplier still has products in the catalogue.");
    }

    // --- products ---------------------------------------------------------

    public List<Product> allProducts() throws SQLException { return products.findAll(); }

    public List<Product> searchProducts(String term) throws SQLException {
        return (term == null || term.isBlank()) ? products.findAll() : products.search(term);
    }

    public List<Product> lowStock() throws SQLException { return products.findLowStock(); }

    public void addProduct(Product p) throws SQLException, RuleException {
        validate(p);
        try {
            products.insert(p);
        } catch (SQLException e) {
            throw new RuleException("The SKU " + p.sku() + " is already in the catalogue.");
        }
    }

    public void updateProduct(Product p) throws SQLException, RuleException {
        validate(p);
        products.update(p);
    }

    public void deleteProduct(int id) throws SQLException, RuleException {
        Product p = products.findById(id);
        if (p == null) throw new RuleException("That product no longer exists.");
        if (p.quantity() > 0)
            throw new RuleException("There are still " + p.quantity() +
                    " units in stock. Issue them out before removing the product.");
        products.delete(id);
    }

    private void validate(Product p) throws RuleException {
        if (p.sku() == null || p.sku().isBlank()) throw new RuleException("A product needs a SKU.");
        if (p.name() == null || p.name().isBlank()) throw new RuleException("A product needs a name.");
        if (p.price() <= 0) throw new RuleException("The price must be more than zero.");
        if (p.reorderLevel() < 0) throw new RuleException("The re-order level cannot be negative.");
    }

    // --- stock movements --------------------------------------------------

    /** Goods in: writes the ledger entry and raises the stock figure as one unit of work. */
    public void receive(int productId, int quantity, String note)
            throws SQLException, RuleException {
        if (quantity <= 0) throw new RuleException("Quantity must be more than zero.");
        move(productId, StockMovement.IN, quantity, note);
    }

    /** Goods out: refuses to issue more than is actually on the shelf. */
    public void issue(int productId, int quantity, String note)
            throws SQLException, RuleException {
        if (quantity <= 0) throw new RuleException("Quantity must be more than zero.");
        move(productId, StockMovement.OUT, quantity, note);
    }

    private void move(int productId, String type, int quantity, String note)
            throws SQLException, RuleException {
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);                       // ledger and stock move together
            try {
                int available = products.quantityOf(c, productId);
                if (available < 0) throw new RuleException("That product no longer exists.");
                if (StockMovement.OUT.equals(type) && quantity > available)
                    throw new RuleException("Only " + available + " units are in stock - " +
                            "cannot issue " + quantity + ".");

                movements.insert(c, productId, type, quantity, note);
                products.changeQuantity(c, productId,
                        StockMovement.IN.equals(type) ? quantity : -quantity);
                c.commit();
            } catch (SQLException | RuleException e) {
                c.rollback();                             // no half-written stock changes
                throw e;
            }
        }
    }

    public List<StockMovement> recentMovements(int limit) throws SQLException {
        return movements.recent(limit);
    }

    public List<StockMovement> historyOf(int productId) throws SQLException {
        return movements.forProduct(productId);
    }

    // --- reports ----------------------------------------------------------

    public int productCount() throws SQLException { return products.count(); }

    public int supplierCount() throws SQLException { return suppliers.count(); }

    public int lowStockCount() throws SQLException { return products.findLowStock().size(); }

    public double stockValue() throws SQLException { return products.stockValue(); }

    public Map<String, Double> valueBySupplier() throws SQLException {
        return products.valueBySupplier();
    }

    public Map<String, Integer> movementTotals() throws SQLException {
        return movements.totalsByType();
    }

    public Map<String, Integer> topIssued(int limit) throws SQLException {
        return movements.topIssued(limit);
    }
}
