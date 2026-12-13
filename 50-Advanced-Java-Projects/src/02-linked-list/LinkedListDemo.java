class LinkedList<T> {
    private static class Node<T> {
        T value; Node<T> next;
        Node(T value) { this.value = value; }
    }

    private Node<T> head;
    private int size;

    void addLast(T value) {
        Node<T> node = new Node<>(value);
        if (head == null) { head = node; }
        else {
            Node<T> cur = head;
            while (cur.next != null) cur = cur.next;
            cur.next = node;
        }
        size++;
    }

    boolean remove(T value) {
        if (head == null) return false;
        if (head.value.equals(value)) { head = head.next; size--; return true; }
        Node<T> cur = head;
        while (cur.next != null && !cur.next.value.equals(value)) cur = cur.next;
        if (cur.next == null) return false;
        cur.next = cur.next.next;      // unlink the matched node
        size--;
        return true;
    }

    void reverse() {
        Node<T> prev = null, cur = head;
        while (cur != null) {
            Node<T> next = cur.next;   // remember where we were going
            cur.next = prev;           // flip the pointer backwards
            prev = cur;                // step everything forward
            cur = next;
        }
        head = prev;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Node<T> c = head; c != null; c = c.next) sb.append(c.value).append(c.next != null ? ", " : "");
        return sb.append("]").toString();
    }
}

public class LinkedListDemo {
    public static void main(String[] args) {
        LinkedList<Integer> list = new LinkedList<>();
        for (int i = 1; i <= 5; i++) list.addLast(i);
        System.out.println("List    : " + list);
        list.remove(3);
        System.out.println("Removed 3: " + list);
        list.reverse();
        System.out.println("Reversed: " + list);
    }
}
