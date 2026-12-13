import java.util.*;

class Product {
    final String name;
    double price;
    int qty;
    Product(String name, double price, int qty) { this.name = name; this.price = price; this.qty = qty; }
}

public class InventoryDemo {
    private final List<Product> items = new ArrayList<>();

    void add(String name, double price, int qty) { items.add(new Product(name, price, qty)); }

    void restock(String name, int by) {
        items.stream().filter(p -> p.name.equals(name)).findFirst()
             .ifPresent(p -> p.qty += by);
    }

    double totalValue() {
        return items.stream().mapToDouble(p -> p.price * p.qty).sum();
    }

    void lowStock(int threshold) {
        System.out.println("Low stock (< " + threshold + "):");
        items.stream().filter(p -> p.qty < threshold)
             .forEach(p -> System.out.printf("  %-10s qty %d%n", p.name, p.qty));
    }

    public static void main(String[] args) {
        InventoryDemo inv = new InventoryDemo();
        inv.add("Keyboard", 2499, 12);
        inv.add("Mouse", 999, 3);
        inv.add("Monitor", 15999, 5);
        inv.restock("Mouse", 20);

        System.out.printf("Total inventory value: Rs %.2f%n", inv.totalValue());
        inv.lowStock(10);
    }
}
