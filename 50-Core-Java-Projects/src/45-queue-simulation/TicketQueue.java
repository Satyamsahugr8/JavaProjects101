import java.util.*;

public class TicketQueue {
    public static void main(String[] args) {
        Queue<String> line = new LinkedList<>();

        line.offer("Aditi");     // join the back of the line
        line.offer("Karan");
        line.offer("Meghali");
        System.out.println("Waiting: " + line.size() + ", next up: " + line.peek());

        while (!line.isEmpty()) {
            String served = line.poll();   // serve from the front
            System.out.println("Now serving: " + served);
        }
        System.out.println("Queue empty: " + line.isEmpty());
    }
}
