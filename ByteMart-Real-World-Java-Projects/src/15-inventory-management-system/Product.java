/**
 * One line in the catalogue. The supplier name comes from the DAO's join,
 * and the stock figure is the running total the movements keep up to date.
 */
public record Product(int id, String sku, String name, int supplierId, double price,
                      int quantity, int reorderLevel, String supplierName) {

    /** True when stock has fallen to the point where it should be re-ordered. */
    public boolean lowStock() {
        return quantity <= reorderLevel;
    }

    public double stockValue() {
        return price * quantity;
    }

    @Override
    public String toString() {
        return sku + " - " + name;
    }
}
