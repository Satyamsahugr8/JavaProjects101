import java.util.*;
import java.util.stream.*;

record Person(String name, String city, int age) {}

public class CollectorsDemo {
    public static void main(String[] args) {
        List<Person> people = List.of(
            new Person("Aditi", "Delhi", 30),
            new Person("Karan", "Mumbai", 25),
            new Person("Meghali", "Delhi", 28),
            new Person("Rahul", "Mumbai", 35),
            new Person("Sara", "Delhi", 22)
        );

        Map<String, List<Person>> byCity = people.stream()
            .collect(Collectors.groupingBy(Person::city));
        byCity.forEach((city, list) ->
            System.out.println(city + ": " + list.stream().map(Person::name).toList()));

        Map<String, Double> avgAgeByCity = people.stream()
            .collect(Collectors.groupingBy(Person::city, Collectors.averagingInt(Person::age)));
        System.out.println("Average age by city: " + avgAgeByCity);

        Map<Boolean, List<Person>> adultsOver28 = people.stream()
            .collect(Collectors.partitioningBy(p -> p.age() >= 28));
        System.out.println("28 and over: " +
            adultsOver28.get(true).stream().map(Person::name).toList());
    }
}
