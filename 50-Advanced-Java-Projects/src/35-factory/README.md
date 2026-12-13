# 35 · Factory Pattern

Ask for a thing by name; get the right object back.

A factory that creates the right Shape subclass from a string, so callers depend on the interface and never on the concrete classes. The Factory pattern centralises object creation, which is exactly what you want when the set of types might grow.

## Run

```bash
cd src/35-factory
javac FactoryDemo.java && java FactoryDemo
```
