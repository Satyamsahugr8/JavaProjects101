# 15 · Sudoku Solver

Backtracking that actually fills in a real puzzle.

A Sudoku solver that fills empty cells by trying digits and backtracking on contradictions. It is N-Queens grown up: the same try-recurse-undo skeleton, but with the richer constraints of rows, columns and boxes - and a genuinely satisfying result.

## Run

```bash
cd src/15-sudoku-solver
javac Sudoku.java && java Sudoku
```
