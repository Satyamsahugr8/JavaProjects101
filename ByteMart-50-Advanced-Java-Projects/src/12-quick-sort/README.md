# 12 · Quick Sort

Partition around a pivot - fast in practice.

Quicksort picks a pivot, partitions the array so smaller elements sit left and larger sit right, then recurses on each side. It sorts in place and is the fastest general-purpose sort in practice - and the partition step is a genuinely elegant piece of pointer work.

## Run

```bash
cd src/12-quick-sort
javac QuickSort.java && java QuickSort
```
