interface Coffee {
    double cost();
    String description();
}

class Espresso implements Coffee {
    public double cost() { return 80; }
    public String description() { return "Espresso"; }
}

abstract class AddOn implements Coffee {
    protected final Coffee base;
    AddOn(Coffee base) { this.base = base; }
}

class Milk extends AddOn {
    Milk(Coffee base) { super(base); }
    public double cost() { return base.cost() + 20; }
    public String description() { return base.description() + " + Milk"; }
}

class Whip extends AddOn {
    Whip(Coffee base) { super(base); }
    public double cost() { return base.cost() + 30; }
    public String description() { return base.description() + " + Whip"; }
}

public class DecoratorDemo {
    public static void main(String[] args) {
        Coffee order = new Whip(new Milk(new Espresso()));   // wrap, then wrap again
        System.out.println(order.description() + " = Rs " + order.cost());

        Coffee plain = new Espresso();
        System.out.println(plain.description() + " = Rs " + plain.cost());
    }
}
