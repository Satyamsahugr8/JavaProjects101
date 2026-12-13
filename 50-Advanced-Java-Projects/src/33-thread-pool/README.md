# 33 · Thread Pool (ExecutorService)

Reuse threads and collect results with Futures.

Submit tasks to an ExecutorService thread pool and collect their results through Futures. Creating a thread per task does not scale; a pool reuses a fixed set of threads, and Callables that return values via Futures are how you get answers back out.

## Run

```bash
cd src/33-thread-pool
javac ThreadPoolDemo.java && java ThreadPoolDemo
```
