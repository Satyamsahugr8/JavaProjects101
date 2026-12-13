# 11 · Merge Sort

Divide, sort the halves, merge - guaranteed n log n.

Merge sort splits the array in half, sorts each half recursively, and merges the two sorted halves back together. It is the cleanest introduction to divide-and-conquer, and unlike quicksort it guarantees n-log-n performance every time.

## Run

```bash
cd src/11-merge-sort
javac MergeSort.java && java MergeSort
```
