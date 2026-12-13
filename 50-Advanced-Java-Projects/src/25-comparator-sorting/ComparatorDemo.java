import java.util.*;

record Employee(String name, String dept, int salary) {}

public class ComparatorDemo {
    public static void main(String[] args) {
        List<Employee> staff = new ArrayList<>(List.of(
            new Employee("Aditi", "Eng", 90000),
            new Employee("Karan", "Sales", 75000),
            new Employee("Meghali", "Eng", 90000),
            new Employee("Rahul", "Sales", 80000)
        ));

        staff.sort(Comparator.comparingInt(Employee::salary).reversed()
                             .thenComparing(Employee::name));      // tie-break by name
        System.out.println("By salary desc, then name:");
        staff.forEach(e -> System.out.printf("  %-8s %-6s %d%n", e.name(), e.dept(), e.salary()));

        staff.sort(Comparator.comparing(Employee::dept)
                             .thenComparing(Employee::name));
        System.out.println("By dept, then name:");
        staff.forEach(e -> System.out.printf("  %-6s %s%n", e.dept(), e.name()));
    }
}
