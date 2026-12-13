# 17 · Longest Common Subsequence

The overlap between two sequences - the diff engine.

The longest common subsequence of two strings, via dynamic programming. It is the idea behind file-diff tools and DNA comparison: not the longest shared substring, but the longest shared subsequence, and the DP table that finds it also lets you reconstruct it.

## Run

```bash
cd src/17-lcs
javac LCS.java && java LCS
```
