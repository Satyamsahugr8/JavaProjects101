# 49 · In-Memory Key-Value Store

A tiny database - with TTL and persistence.

A miniature key-value store supporting put, get, delete, expiry (time-to-live) and snapshotting to disk. It is a small taste of how real databases like Redis think, and it ties together generics, maps, time handling and file I/O into one coherent systems project.

## Run

```bash
cd src/49-kv-store
javac KVStore.java && java KVStore
```
