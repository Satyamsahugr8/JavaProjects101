import java.time.LocalDate;

/** One goods-in or goods-out entry. Movements are never edited, only added. */
public record StockMovement(int id, int productId, String type, int quantity,
                            LocalDate movedOn, String note, String sku, String productName) {

    public static final String IN = "IN";
    public static final String OUT = "OUT";
}
