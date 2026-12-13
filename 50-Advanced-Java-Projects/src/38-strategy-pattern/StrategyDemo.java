interface PaymentStrategy {
    String pay(double amount);
}

class CardPayment implements PaymentStrategy {
    private final String last4;
    CardPayment(String last4) { this.last4 = last4; }
    public String pay(double amount) { return "Rs " + amount + " on card ****" + last4; }
}

class WalletPayment implements PaymentStrategy {
    public String pay(double amount) { return "Rs " + amount + " from wallet balance"; }
}

class Checkout {
    private PaymentStrategy strategy;
    void setStrategy(PaymentStrategy s) { this.strategy = s; }
    void pay(double amount) { System.out.println("Paid " + strategy.pay(amount)); }
}

public class StrategyDemo {
    public static void main(String[] args) {
        Checkout checkout = new Checkout();

        checkout.setStrategy(new CardPayment("4242"));
        checkout.pay(999);

        checkout.setStrategy(new WalletPayment());   // swap the algorithm, same caller
        checkout.pay(299);
    }
}
