import java.util.*;

class Task {
    String title;
    boolean done;
    Task(String title) { this.title = title; }
}

public class TodoDemo {
    private final List<Task> tasks = new ArrayList<>();

    void add(String title) { tasks.add(new Task(title)); }
    void complete(int index) { if (index >= 0 && index < tasks.size()) tasks.get(index).done = true; }
    void remove(int index) { if (index >= 0 && index < tasks.size()) tasks.remove(index); }

    void print() {
        System.out.println("To-do list:");
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            System.out.printf("  [%s] %d. %s%n", t.done ? "x" : " ", i + 1, t.title);
        }
    }

    public static void main(String[] args) {
        TodoDemo app = new TodoDemo();
        app.add("Write Java pack");
        app.add("Test every project");
        app.add("Ship it");
        app.complete(0);
        app.remove(1);
        app.print();
    }
}
