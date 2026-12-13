import java.util.*;

class Meal {
    final List<String> items;
    final double price;
    private Meal(List<String> items, double price) { this.items = items; this.price = price; }

    static class Builder {
        private final List<String> items = new ArrayList<>();
        private double price = 0;
        Builder add(String item, double cost) { items.add(item); price += cost; return this; }
        Meal build() { return new Meal(List.copyOf(items), price); }
    }

    public String toString() { return items + " = Rs " + price; }
}

class MealDirector {
    static Meal valueMeal() {
        return new Meal.Builder().add("Burger", 120).add("Fries", 60).add("Cola", 40).build();
    }
    static Meal veggieMeal() {
        return new Meal.Builder().add("Veg Wrap", 100).add("Salad", 80).add("Juice", 50).build();
    }
}

public class MealBuilderDemo {
    public static void main(String[] args) {
        System.out.println("Value  : " + MealDirector.valueMeal());
        System.out.println("Veggie : " + MealDirector.veggieMeal());

        Meal custom = new Meal.Builder().add("Pizza", 250).add("Garlic Bread", 90).build();
        System.out.println("Custom : " + custom);
    }
}
