import java.util.*;

public class MinHeap {
    private final List<Integer> heap = new ArrayList<>();

    void insert(int value) {
        heap.add(value);
        siftUp(heap.size() - 1);
    }

    int extractMin() {
        if (heap.isEmpty()) throw new NoSuchElementException();
        int min = heap.get(0);
        int last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) { heap.set(0, last); siftDown(0); }
        return min;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap.get(i) >= heap.get(parent)) break;
            swap(i, parent);
            i = parent;
        }
    }

    private void siftDown(int i) {
        int n = heap.size();
        while (true) {
            int smallest = i, l = 2 * i + 1, r = 2 * i + 2;
            if (l < n && heap.get(l) < heap.get(smallest)) smallest = l;
            if (r < n && heap.get(r) < heap.get(smallest)) smallest = r;
            if (smallest == i) break;
            swap(i, smallest);
            i = smallest;
        }
    }

    private void swap(int a, int b) { Collections.swap(heap, a, b); }
    boolean isEmpty() { return heap.isEmpty(); }

    public static void main(String[] args) {
        MinHeap h = new MinHeap();
        for (int v : new int[]{5, 3, 8, 1, 9, 2, 7}) h.insert(v);
        System.out.print("Extracted in order: ");
        while (!h.isEmpty()) System.out.print(h.extractMin() + " ");
        System.out.println();
    }
}
