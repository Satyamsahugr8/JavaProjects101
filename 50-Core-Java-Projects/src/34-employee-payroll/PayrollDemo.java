import java.util.*;

abstract class Employee {
    protected final String name;
    protected final int id;
    Employee(String name, int id) { this.name = name; this.id = id; }
    abstract double monthlyPay();
}

class Salaried extends Employee {
    private final double annualSalary;
    Salaried(String name, int id, double annual) {
        super(name, id);                 // set the shared fields
        this.annualSalary = annual;
    }
    double monthlyPay() { return annualSalary / 12; }
}

class Hourly extends Employee {
    private final double rate;
    private final int hours;
    Hourly(String name, int id, double rate, int hours) {
        super(name, id);
        this.rate = rate;
        this.hours = hours;
    }
    double monthlyPay() { return rate * hours; }
}

public class PayrollDemo {
    public static void main(String[] args) {
        List<Employee> staff = List.of(
            new Salaried("Meghali", 1, 1_200_000),
            new Hourly("Rahul", 2, 400, 160)
        );
        for (Employee e : staff) {
            System.out.printf("#%d %-8s pays %.2f/month%n", e.id, e.name, e.monthlyPay());
        }
    }
}
