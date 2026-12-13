# 38 · Strategy Pattern

Swap the algorithm without touching the caller.

A payment processor that accepts a strategy for how to pay - card, wallet or bank - and treats them all identically. The Strategy pattern lets a family of algorithms be interchangeable behind one interface, which is how you keep a class open to new behaviour but closed to modification.

## Run

```bash
cd src/38-strategy-pattern
javac StrategyDemo.java && java StrategyDemo
```
