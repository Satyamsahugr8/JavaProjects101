import java.util.*;
import java.util.function.Consumer;

class WeatherStation {
    private final List<Consumer<Double>> observers = new ArrayList<>();
    private double temperature;

    void subscribe(Consumer<Double> observer) { observers.add(observer); }

    void setTemperature(double t) {
        this.temperature = t;
        observers.forEach(o -> o.accept(t));    // broadcast to everyone
    }
}

public class ObserverDemo {
    public static void main(String[] args) {
        WeatherStation station = new WeatherStation();

        station.subscribe(t -> System.out.println("Phone display : " + t + " C"));
        station.subscribe(t -> System.out.println("Web widget    : " + t + " C"));
        station.subscribe(t -> {
            if (t > 40) System.out.println("ALERT: heatwave!");
        });

        System.out.println("-- setting 25 --");
        station.setTemperature(25);
        System.out.println("-- setting 42 --");
        station.setTemperature(42);
    }
}
