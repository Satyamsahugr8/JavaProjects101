class Pair<A, B> {
    final A first;
    final B second;
    Pair(A first, B second) { this.first = first; this.second = second; }
    Pair<B, A> swap() { return new Pair<>(second, first); }
    public String toString() { return "(" + first + ", " + second + ")"; }
}

public class GenericPairDemo {

    // Bounded type: T must be Comparable, so compareTo is available.
    static <T extends Comparable<T>> T max(T a, T b) {
        return a.compareTo(b) >= 0 ? a : b;
    }

    public static void main(String[] args) {
        Pair<String, Integer> p = new Pair<>("age", 30);
        System.out.println("Pair    : " + p);
        System.out.println("Swapped : " + p.swap());

        System.out.println("max(3, 7)        = " + max(3, 7));
        System.out.println("max('a', 'z')    = " + max("apple", "zebra"));
    }
}
