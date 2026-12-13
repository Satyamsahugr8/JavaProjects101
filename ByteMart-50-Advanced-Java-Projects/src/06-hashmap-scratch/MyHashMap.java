import java.util.*;

public class MyHashMap<K, V> {
    private static class Entry<K, V> {
        final K key; V value;
        Entry(K key, V value) { this.key = key; this.value = value; }
    }

    private List<Entry<K, V>>[] buckets;
    private int size = 0;

    @SuppressWarnings("unchecked")
    MyHashMap() {
        buckets = new List[16];
        for (int i = 0; i < buckets.length; i++) buckets[i] = new ArrayList<>();
    }

    private int indexFor(K key) {
        return (key.hashCode() & 0x7fffffff) % buckets.length;   // non-negative bucket
    }

    void put(K key, V value) {
        List<Entry<K, V>> bucket = buckets[indexFor(key)];
        for (Entry<K, V> e : bucket) {
            if (e.key.equals(key)) { e.value = value; return; }   // update in the chain
        }
        bucket.add(new Entry<>(key, value));
        size++;
    }

    V get(K key) {
        for (Entry<K, V> e : buckets[indexFor(key)]) {
            if (e.key.equals(key)) return e.value;
        }
        return null;
    }

    int size() { return size; }

    public static void main(String[] args) {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("apple", 3);
        map.put("banana", 5);
        map.put("apple", 10);          // updates, does not duplicate
        System.out.println("apple  = " + map.get("apple"));
        System.out.println("banana = " + map.get("banana"));
        System.out.println("cherry = " + map.get("cherry"));
        System.out.println("size   = " + map.size());
    }
}
