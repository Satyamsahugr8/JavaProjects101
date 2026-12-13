# ByteMart · 50 Core Java Projects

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

A couple of projects (like the guessing game) read input; sample input is fed automatically, and you can type your own when you run them.

## The projects

### Language Basics

- **01 FizzBuzz** — The classic — loops, modulo and conditionals in one. `src/01-fizzbuzz/`
- **02 Temperature Converter** — Celsius, Fahrenheit and Kelvin, both ways. `src/02-temperature-converter/`
- **03 Console Calculator** — Four operations, chosen with a switch. `src/03-calculator/`
- **04 Multiplication Table** — Nested loops, laid out in a neat grid. `src/04-multiplication-table/`
- **05 Prime Number Checker** — Is it prime? And every prime up to N. `src/05-prime-checker/`
- **06 Leap Year Checker** — The rule with the exception to the exception. `src/06-leap-year/`
- **07 Simple & Compound Interest** — Two formulas, and the gap between them. `src/07-simple-interest/`
- **08 Grade Calculator** — Marks in, letter grade out. `src/08-grade-calculator/`
- **09 Digit Operations** — Reverse a number and sum its digits — no Strings. `src/09-digit-operations/`
- **10 BMI Calculator** — Height, weight, and a category. `src/10-bmi-calculator/`

### Numbers & Math

- **11 Factorial** — The same answer two ways: a loop and recursion. `src/11-factorial/`
- **12 Fibonacci Series** — Each number is the sum of the two before it. `src/12-fibonacci/`
- **13 GCD and LCM** — Euclid's 2000-year-old algorithm, in five lines. `src/13-gcd-lcm/`
- **14 Armstrong Numbers** — A number equal to the sum of its own digits, each cubed. `src/14-armstrong/`
- **15 Palindrome Number** — Reads the same backwards — checked with maths, not Strings. `src/15-palindrome-number/`
- **16 Pattern Printing** — Pyramids and triangles from nested loops. `src/16-pattern-printing/`
- **17 Perfect Numbers** — A number that equals the sum of its own divisors. `src/17-perfect-number/`
- **18 Base Converter** — Decimal to binary, octal and hex — by hand. `src/18-base-converter/`
- **19 Series Summation** — Sum famous mathematical series, term by term. `src/19-series-sum/`
- **20 Number Guessing Game** — Guess the secret — with higher/lower hints. `src/20-number-guessing/`

### Strings & Arrays

- **21 String Reversal** — Three ways to turn a String around. `src/21-string-reversal/`
- **22 Palindrome String** — Same forwards and backwards — ignoring case and spaces. `src/22-palindrome-string/`
- **23 Vowel & Consonant Counter** — Tally the letters, category by category. `src/23-vowel-consonant/`
- **24 Anagram Checker** — Same letters, rearranged. `src/24-anagram-checker/`
- **25 Word Frequency** — Which words appear most, and how often. `src/25-word-frequency/`
- **26 Array Statistics** — Min, max, sum, average — in a single pass. `src/26-array-stats/`
- **27 Linear & Binary Search** — Two ways to find a value — and why one needs sorted data. `src/27-search/`
- **28 Bubble Sort** — The first sort everyone learns — and understands. `src/28-bubble-sort/`
- **29 Second Largest Element** — Find the runner-up in a single pass — no sorting. `src/29-second-largest/`
- **30 Matrix Operations** — Add, multiply and transpose 2D arrays. `src/30-matrix-operations/`

### OOP Fundamentals

- **31 Bank Account** — Encapsulation: the balance nobody can touch directly. `src/31-bank-account/`
- **32 Student Record** — A class that carries data and knows how to describe itself. `src/32-student-record/`
- **33 Shape Areas (Abstract)** — One abstract idea, many concrete shapes. `src/33-shape-area/`
- **34 Employee Payroll** — A base class, and subclasses that pay differently. `src/34-employee-payroll/`
- **35 Animal Sounds (Interface)** — A contract every animal must honour. `src/35-animal-sounds/`
- **36 Method Overloading** — One method name, many signatures. `src/36-method-overloading/`
- **37 Complex Number** — Build a new kind of number, with its own arithmetic. `src/37-complex-number/`
- **38 Library & Books (Composition)** — A library HAS books — composition, not inheritance. `src/38-library-book/`
- **39 Enums: Planets** — An enum that carries data and does maths. `src/39-enum-planets/`
- **40 Fraction Arithmetic** — Exact fractions that always reduce themselves. `src/40-fraction/`

### Collections, Exceptions & Files

- **41 To-Do List (ArrayList)** — Add, complete and remove — the ArrayList workhorse. `src/41-todo-list/`
- **42 Phone Book (HashMap)** — Instant lookup by name — that's what a map is for. `src/42-phone-book/`
- **43 Unique Elements (Set)** — Remove duplicates for free — a Set has no room for them. `src/43-unique-elements/`
- **44 Stack: Balanced Brackets** — The classic use of a stack — matching brackets. `src/44-stack-brackets/`
- **45 Queue: Ticket Counter** — First in, first served — a queue in action. `src/45-queue-simulation/`
- **46 Custom Exceptions** — Throw errors that mean something. `src/46-custom-exception/`
- **47 File Read & Write** — Save data to disk and read it back. `src/47-file-io/`
- **48 Word Counter (File)** — Read a file, count its words, report the top ones. `src/48-word-counter-file/`
- **49 Inventory Manager** — CRUD over a list of products, done properly. `src/49-inventory/`
- **50 Contact Manager (Capstone)** — Everything in this pack, in one small app. `src/50-contact-manager/`

## Licence

For personal learning and portfolio use. Ship what you build with it.

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in
