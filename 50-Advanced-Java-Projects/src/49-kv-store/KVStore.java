import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class KVStore {

    private static class Entry {
        final String value;
        final long expiresAt;    // 0 = never
        Entry(String value, long expiresAt) { this.value = value; this.expiresAt = expiresAt; }
    }

    private final Map<String, Entry> data = new HashMap<>();

    void put(String key, String value) { data.put(key, new Entry(value, 0)); }

    void put(String key, String value, long ttlMillis) {
        data.put(key, new Entry(value, System.currentTimeMillis() + ttlMillis));
    }

    String get(String key) {
        Entry e = data.get(key);
        if (e == null) return null;
        if (e.expiresAt != 0 && System.currentTimeMillis() > e.expiresAt) {
            data.remove(key);            // lazily evict the expired entry
            return null;
        }
        return e.value;
    }

    void delete(String key) { data.remove(key); }
    int size() { return data.size(); }

    void snapshot(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        data.forEach((k, e) -> { if (get(k) != null) lines.add(k + "=" + e.value); });
        Files.write(file, lines);
    }

    public static void main(String[] args) throws Exception {
        KVStore store = new KVStore();
        store.put("name", "ByteMart");
        store.put("session", "abc123", 50);    // expires in 50 ms

        System.out.println("name    = " + store.get("name"));
        System.out.println("session = " + store.get("session"));
        Thread.sleep(80);
        System.out.println("session after 80ms = " + store.get("session"));   // null, expired

        Path snap = Path.of("kv-snapshot.txt");
        store.snapshot(snap);
        System.out.println("Snapshot lines: " + Files.readAllLines(snap));
        Files.deleteIfExists(snap);
    }
}
