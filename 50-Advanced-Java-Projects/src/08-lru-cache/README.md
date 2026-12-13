# 08 · LRU Cache

A fixed-size cache that evicts the least recently used.

A least-recently-used cache combining a hash map for O(1) lookup with a doubly linked list for O(1) reordering. This is a genuine interview favourite, and it teaches why two data structures working together can beat either one alone.

## Run

```bash
cd src/08-lru-cache
javac LRUCache.java && java LRUCache
```
