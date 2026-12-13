# 26 · Optional: No More Nulls

Make 'might be absent' explicit and safe.

Use Optional to represent a value that might be missing, instead of returning null and hoping the caller checks. Optional turns the possibility of absence into something the compiler and the reader can see - and chains cleanly with map and orElse.

## Run

```bash
cd src/26-optional
javac OptionalDemo.java && java OptionalDemo
```
