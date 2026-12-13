import java.util.*;

class Stack<T> {
    private Object[] data = new Object[8];
    private int size = 0;

    void push(T item) {
        if (size == data.length) data = Arrays.copyOf(data, size * 2);  // grow
        data[size++] = item;
    }

    @SuppressWarnings("unchecked")
    T pop() {
        if (size == 0) throw new NoSuchElementException("stack is empty");
        T item = (T) data[--size];
        data[size] = null;             // let the popped object be garbage-collected
        return item;
    }

    @SuppressWarnings("unchecked")
    T peek() {
        if (size == 0) throw new NoSuchElementException("stack is empty");
        return (T) data[size - 1];
    }

    boolean isEmpty() { return size == 0; }
    int size() { return size; }
}

public class GenericStackDemo {
    public static void main(String[] args) {
        Stack<String> s = new Stack<>();
        s.push("a"); s.push("b"); s.push("c");
        System.out.println("Size: " + s.size() + ", top: " + s.peek());
        while (!s.isEmpty()) System.out.print(s.pop() + " ");
        System.out.println();

        Stack<Integer> nums = new Stack<>();     // same class, different type
        for (int i = 1; i <= 10; i++) nums.push(i);   // forces a resize
        System.out.println("Ints size after growth: " + nums.size());
    }
}
