# ByteMart · 50 Advanced Java Projects

> **Start here:** double-click **`Browse projects.html`** in this folder. It opens in
> your browser and lets you read every project, its full source code, and the exact
> commands to run it. It works offline — nothing is downloaded, no server needed.

100% pure Java — just the JDK. No Maven, no Gradle, no dependencies.
Every project is a self-contained folder you can compile and run on its own.

## What you need

A JDK (Java 17 or newer). Check with:

```bash
java -version
javac -version
```

If `javac` is missing, install a JDK (e.g. Temurin, or `openjdk-21-jdk`).

## Run any project

Each project lives in its own folder under `src/`. To run one:

```bash
cd src/01-...
javac Main.java && java Main
```

GUI projects (marked) open a window and need a desktop; everything else runs straight in the console.

## The projects

### Data Structures

- **01 Generic Stack** — Build your own type-safe stack from an array. `src/01-generic-stack/`
- **02 Singly Linked List** — Nodes and pointers — the structure behind everything. `src/02-linked-list/`
- **03 Binary Search Tree** — Ordered data, fast lookups, and an in-order walk. `src/03-binary-search-tree/`
- **04 Min Heap** — Always hand you the smallest — a priority queue by hand. `src/04-min-heap/`
- **05 Graph: BFS & DFS** — Explore a network breadth-first and depth-first. `src/05-graph-traversal/`
- **06 HashMap From Scratch** — Buckets, hashing and collisions — what a map really is. `src/06-hashmap-scratch/`
- **07 Trie (Prefix Tree)** — The structure behind autocomplete. `src/07-trie/`
- **08 LRU Cache** — A fixed-size cache that evicts the least recently used. `src/08-lru-cache/`
- **09 Union-Find** — Are these two connected? Answered almost instantly. `src/09-union-find/`
- **10 Dijkstra's Shortest Path** — The shortest route through a weighted network. `src/10-dijkstra/`

### Algorithms

- **11 Merge Sort** — Divide, sort the halves, merge - guaranteed n log n. `src/11-merge-sort/`
- **12 Quick Sort** — Partition around a pivot - fast in practice. `src/12-quick-sort/`
- **13 0/1 Knapsack (DP)** — Maximise value under a weight limit - the DP classic. `src/13-knapsack/`
- **14 N-Queens (Backtracking)** — Place N queens so none attack - by trying and undoing. `src/14-n-queens/`
- **15 Sudoku Solver** — Backtracking that actually fills in a real puzzle. `src/15-sudoku-solver/`
- **16 KMP String Search** — Find a pattern in text without ever re-scanning. `src/16-kmp-search/`
- **17 Longest Common Subsequence** — The overlap between two sequences - the diff engine. `src/17-lcs/`
- **18 Maze Solver (BFS)** — Find the shortest way out of a grid. `src/18-maze-solver/`
- **19 Coin Change (DP)** — Fewest coins for an amount - and the count of ways. `src/19-coin-change/`
- **20 Expression Evaluator** — Turn '3 + 4 * 2' into 11 - with two stacks. `src/20-expression-evaluator/`

### Generics, Streams & Functional

- **21 Generic Pair & Bounds** — Type parameters, bounded types, and why they matter. `src/21-generic-pair/`
- **22 Stream Processing** — Filter, map and reduce a collection declaratively. `src/22-stream-processing/`
- **23 Collectors & Grouping** — Group, partition and summarise in one call. `src/23-collectors-grouping/`
- **24 Custom Functional Interfaces** — Pass behaviour around like data. `src/24-functional-interfaces/`
- **25 Comparator Sorting** — Sort objects any way you like - and chain the rules. `src/25-comparator-sorting/`
- **26 Optional: No More Nulls** — Make 'might be absent' explicit and safe. `src/26-optional/`
- **27 Lambda Strategy Calculator** — Swap algorithms at runtime by passing a lambda. `src/27-lambda-strategy/`
- **28 Method References** — The four kinds, and when each reads best. `src/28-method-references/`
- **29 Stream Statistics** — Real analytics over a dataset, no loops. `src/29-stream-statistics/`
- **30 Fluent Builder** — Construct complex objects readably, step by step. `src/30-builder-fluent/`

### Concurrency & Design Patterns

- **31 Threads & Runnable** — Do several things at once - and wait for them all. `src/31-threads-runnable/`
- **32 Producer-Consumer** — The classic coordination problem, solved cleanly. `src/32-producer-consumer/`
- **33 Thread Pool (ExecutorService)** — Reuse threads and collect results with Futures. `src/33-thread-pool/`
- **34 Singleton Pattern** — Exactly one instance - done the safe way. `src/34-singleton/`
- **35 Factory Pattern** — Ask for a thing by name; get the right object back. `src/35-factory/`
- **36 Observer Pattern** — Notify many listeners when one thing changes. `src/36-observer/`
- **37 Builder Pattern (Director)** — A director that scripts common builds. `src/37-builder-pattern/`
- **38 Strategy Pattern** — Swap the algorithm without touching the caller. `src/38-strategy-pattern/`
- **39 Decorator Pattern** — Wrap an object to add behaviour, layer by layer. `src/39-decorator/`
- **40 Synchronized Bank** — Why concurrent code needs locks - shown, not told. `src/40-bank-sync/`

### Real-World, GUI & Systems

- **41 Swing Calculator** *(GUI)* — A real windowed calculator with a button grid. `src/41-swing-calculator/`
- **42 Swing Notes App** *(GUI)* — A two-pane notebook that saves to disk. `src/42-swing-notes/`
- **43 Swing Tic-Tac-Toe** *(GUI)* — A clickable board with win detection. `src/43-swing-tictactoe/`
- **44 Swing Stopwatch** *(GUI)* — Start, stop and reset - driven by a Swing Timer. `src/44-swing-stopwatch/`
- **45 Swing Paint App** *(GUI)* — Draw with the mouse on a custom canvas. `src/45-swing-paint/`
- **46 Bank Management System** — A full console CRUD system with file storage. `src/46-bank-management/`
- **47 Library Management System** — Members, books, and a borrowing ledger. `src/47-library-management/`
- **48 Quiz Engine** — A data-driven quiz that scores itself. `src/48-quiz-engine/`
- **49 In-Memory Key-Value Store** — A tiny database - with TTL and persistence. `src/49-kv-store/`
- **50 Mini JSON Parser (Capstone)** — Everything you have learned, parsing real JSON. `src/50-json-parser/`

## Licence

For personal learning and portfolio use. Ship what you build with it.

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in
