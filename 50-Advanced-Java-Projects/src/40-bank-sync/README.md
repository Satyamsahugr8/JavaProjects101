# 40 · Synchronized Bank

Why concurrent code needs locks - shown, not told.

A bank account hammered by many threads at once, demonstrating the race condition you get without synchronization and the correctness you get with it. This is the single most important concurrency lesson: shared mutable state needs protection, and here you can see exactly what happens without it.

## Run

```bash
cd src/40-bank-sync
javac BankSyncDemo.java && java BankSyncDemo
```
