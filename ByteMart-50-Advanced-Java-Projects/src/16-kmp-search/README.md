# 16 · KMP String Search

Find a pattern in text without ever re-scanning.

The Knuth-Morris-Pratt algorithm finds a pattern in text in linear time by precomputing how far to jump on a mismatch, so it never re-examines a character. It is a beautiful example of doing preparatory work up front to make the main loop fast.

## Run

```bash
cd src/16-kmp-search
javac KMP.java && java KMP
```
