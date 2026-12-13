# 34 · Singleton Pattern

Exactly one instance - done the safe way.

The Singleton pattern implemented with an enum and with a thread-safe holder idiom, so there is exactly one instance no matter how many threads ask for it. It is the most argued-about pattern in Java, and seeing it done correctly is worth more than seeing it done at all.

## Run

```bash
cd src/34-singleton
javac SingletonDemo.java && java SingletonDemo
```
