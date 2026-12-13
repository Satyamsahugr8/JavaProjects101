# 27 · Lambda Strategy Calculator

Swap algorithms at runtime by passing a lambda.

A calculator that stores operations in a Map from symbol to lambda, so adding an operation is adding a map entry. This is the Strategy pattern reduced to its essence by lambdas - behaviour selected and swapped at runtime, with almost no ceremony.

## Run

```bash
cd src/27-lambda-strategy
javac LambdaStrategy.java && java LambdaStrategy
```
