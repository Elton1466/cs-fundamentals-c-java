<div align="center">

# Computer Science Fundamentals (ISO C99 & Java 17)

**Curated monorepo of foundational Computer Science projects in ISO C99 and Java 17 — featuring modular C99 libraries tested under ASan/UBSan, an empirical 7-algorithm sorting benchmark, a `BigDecimal` OOP Blackjack engine, and a JavaFX 17 + SQLite MVC/Repository desktop app.**

[![CI](https://img.shields.io/github/actions/workflow/status/Elton1466/cs-fundamentals-c-java/ci.yml?style=flat-square&label=CI)](https://github.com/Elton1466/cs-fundamentals-c-java/actions)
[![ISO C99](https://img.shields.io/badge/ISO_C-99_%2B_ASan%2FUBSan-A8B9CC?style=flat-square&logo=c&logoColor=black)](c-systems-and-algorithms/)
[![Java 17](https://img.shields.io/badge/Java-17_%2B_JUnit_5-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](java-blackjack-cli/)
[![JavaFX](https://img.shields.io/badge/JavaFX-17_%2B_SQLite-007396?style=flat-square)](java-task-manager-javafx/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](LICENSE)

> [🇧🇷 Leia a documentação em Português (PT-BR)](README.pt-BR.md)

</div>

---

## 1. Project Overview

`cs-fundamentals-c-java` consolidates three Computer Science engineering projects across two compiled ecosystems — **ISO C99** and **Java 17** — under one unified build, test, and CI pipeline. Every module separates core logic from user-facing I/O so domain rules, algorithms, memory management, and SQLite persistence are verified by automated tests.

## 2. Problem Statement

Foundational Computer Science exercises (assemblers, sorting algorithms, linked data structures, OOP simulations, and desktop SQL CRUD apps) are often written as untested, single-file scripts. This monorepo refactors those fundamentals into modular, cleanly tested libraries with strict compiler warnings (`-Werror`), memory sanitizers (`ASan`/`UBSan`), dependency injection, and reproducible CI checks.

## 3. Key Features

- **[`c-systems-and-algorithms/`](c-systems-and-algorithms/) (ISO C99):**
  - **Neander Assembler:** Single-pass table-driven assembler translating Neander mnemonics and hex operands (`00`–`FF`) into standard endian-safe 516-byte `.mem` images with line-numbered syntax validation.
  - **Sorting Benchmarks:** 7 sorting algorithms (Bubble, Selection, Insertion, signed-safe base-256 Radix, Merge, median-of-three Quick, and Heap Sort) with `--benchmark [N]` measuring comparisons, writes/swaps, and execution time.
  - **Dynamic Stack & Queue ADTs:** Heap-allocated linked-list `IntStack` (LIFO) and `IntQueue` (FIFO) with $O(1)$ push/pop/enqueue/dequeue and leak-free cleanup verified under AddressSanitizer.
  - **Contact Manager:** Dynamic `ContactBook` with CRUD, case-insensitive exact/substring search, `qsort` alphabetical sorting, and bidirectional pipe-delimited file persistence (`load` + `save`).
- **[`java-blackjack-cli/`](java-blackjack-cli/) (Java 17 + Maven + JUnit 5):**
  - Layered OOP multiplayer Blackjack engine (`dev.elton.blackjack`) with immutable `Card`, injectable `Deck` (supporting scripted deterministic tests), exact `BigDecimal` chip balances and 3:2 Natural Blackjack payouts, dynamic Ace valuation (`1` vs `11`), zero-chip sit-out handling, and box-drawing ASCII card rendering.
- **[`java-task-manager-javafx/`](java-task-manager-javafx/) (Java 17 + JavaFX 17 + SQLite + JUnit 5):**
  - Desktop task manager (`dev.elton.taskmanager`) structured with MVC + `TaskRepository` dependency injection, `SqliteTaskDAO` using parameterized `PreparedStatement` queries (`TaskFilter` enum), `RETURN_GENERATED_KEYS`, `executeUpdate() > 0` row verification, and isolated `@TempDir` JUnit 5 integration tests.

### Visual Showcase

#### ISO C99 — Sorting Benchmark, Neander Assembler & ASan/UBSan Tests
<p align="center">
  <img src="docs/images/c99-benchmark-and-neander.svg" alt="ISO C99 Sorting Benchmark, Neander Assembler, and ASan/UBSan Test Output" width="920" />
</p>

#### JavaFX 17 + SQLite — Desktop Task Manager (MVC + Repository)
<p align="center">
  <img src="docs/images/javafx-task-manager.png" alt="JavaFX 17 and SQLite Desktop Task Manager GUI" width="720" />
</p>

<details>
<summary>View Java 17 Multiplayer Blackjack CLI capture (ASCII cards &amp; BigDecimal payouts)</summary>

<p align="center">
  <img src="docs/images/java-blackjack-cli.svg" alt="Java 17 Multiplayer Blackjack CLI Table and Round Results" width="840" />
</p>

</details>

## 4. Technology Stack

| Module | Technologies | Verification |
| :--- | :--- | :--- |
| **`c-systems-and-algorithms`** | ISO C99, GCC (`-Wall -Wextra -Werror -Wpedantic -Wshadow -Wstrict-prototypes`), GNU Make | 4 `<assert.h>` suites compiled with `-fsanitize=address,undefined` |
| **`java-blackjack-cli`** | Java 17, Maven, JUnit `5.10.2`, JaCoCo `0.8.12` | 17 JUnit 5 tests (`HandTest`, `DeckAndPlayerTest`, `BlackjackGameServiceTest`, `CardAsciiFormatterTest`) |
| **`java-task-manager-javafx`** | Java 17, JavaFX `17.0.8` (FXML + CSS), SQLite JDBC `3.46.1.3`, Maven, JUnit `5.10.2`, JaCoCo `0.8.12` | 5 JUnit 5 tests (`TaskTest`, `SqliteTaskDAOTest` on isolated `@TempDir` SQLite DB) |
| **CI/CD** | GitHub Actions (C99 ASan/UBSan + benchmark smoke test + JDK 17 Maven matrix) | Automated on push & PR to `main` |

## 5. Architecture

```mermaid
flowchart TD
    subgraph C99["c-systems-and-algorithms (ISO C99)"]
        CCLI["src/*_cli.c (CLI & --benchmark)"] --> CLIB["include/*.h + src/*.c (Pure C99 Libraries)"]
        CTEST["tests/test_*.c (ASan + UBSan)"] --> CLIB
    end

    subgraph BJ["java-blackjack-cli (Java 17 OOP)"]
        BJUI["Main + ConsoleUI + CardAsciiFormatter"] --> BJSVC["BlackjackGameService (BigDecimal + Injectable Deck)"]
        BJSVC --> BJMOD["model/* (Card, Hand, Deck, HumanPlayer, Dealer)"]
        BJTEST["JUnit 5 + JaCoCo"] --> BJSVC
    end

    subgraph FX["java-task-manager-javafx (JavaFX + SQLite)"]
        FXUI["App + MainController (FXML + CSS)"] --> FXREPO["TaskRepository -> SqliteTaskDAO(jdbcUrl)"]
        FXREPO --> SQLITE[("SQLite JDBC")]
        FXTEST["JUnit 5 + JaCoCo (@TempDir)"] --> FXREPO
    end
```

## 6. Project Structure

```text
cs-fundamentals-c-java/
├── .github/workflows/ci.yml                 # C99 ASan/UBSan + benchmark + JDK 17 Maven matrix
├── docs/images/                             # Captured terminal SVGs & JavaFX desktop screenshot
├── Makefile                                 # Unified root targets: build, test, benchmark, clean
├── c-systems-and-algorithms/
│   ├── include/                             # Public C99 headers (neander, sorting, adt, contacts)
│   ├── src/                                 # Library implementations + CLI entrypoints
│   ├── examples/sum.asm                     # Sample Neander assembly program
│   ├── tests/                               # 4 <assert.h> unit test suites (ASan + UBSan)
│   └── Makefile
├── java-blackjack-cli/
│   ├── pom.xml                              # Java 17, JUnit 5.10.2, JaCoCo 0.8.12
│   ├── Makefile
│   └── src/
│       ├── main/java/dev/elton/blackjack/{model,service,ui,Main.java}
│       └── test/java/dev/elton/blackjack/{model,service,ui}
├── java-task-manager-javafx/
│   ├── pom.xml                              # Java 17, JavaFX 17.0.8, sqlite-jdbc 3.46.1.3, JaCoCo
│   ├── Makefile
│   └── src/
│       ├── main/java/dev/elton/taskmanager/{model,dao,exception,util,controller,App.java}
│       ├── main/resources/{MainView.fxml,css/style.css}
│       └── test/java/dev/elton/taskmanager/{model,dao}
├── LICENSE
├── README.md
└── README.pt-BR.md
```

## 7. Installation

### Prerequisites
- `gcc` and `make` (for ISO C99 build, sanitizers, and tests)
- JDK `17` and Maven `3.8+` (for Java 17 modules)

```bash
git clone https://github.com/Elton1466/cs-fundamentals-c-java.git
cd cs-fundamentals-c-java
```

## 8. Usage

```bash
# Build all three modules from the repository root
make build

# Run all C99 (ASan/UBSan) and Java 17 (JUnit 5) tests
make test

# Run the empirical C99 sorting benchmark (N = 1000 signed integers)
make benchmark

# Assemble the sample Neander program into a 516-byte .mem image
./c-systems-and-algorithms/build/neander_assembler \
  c-systems-and-algorithms/examples/sum.asm prog1.mem

# Play Java 17 Blackjack CLI
make -C java-blackjack-cli run

# Launch JavaFX 17 SQLite Task Manager GUI
make -C java-task-manager-javafx run
```

## 9. Examples

Empirical output from `make benchmark` (`c-systems-and-algorithms/build/sorting_benchmarks --benchmark 1000`):

```text
Sorting Benchmark (N = 1000 signed integers, range [-10000, 10000])
Algorithm        | Time Avg   |    Comparisons |   Writes/Swaps |  Time (ms) | Verified
---------------------------------------------------------------------------------------
Bubble Sort      | O(n^2)     |         499035 |         250404 |      3.511 | OK
Selection Sort   | O(n^2)     |         499500 |            996 |      1.776 | OK
Insertion Sort   | O(n^2)     |         251401 |         250404 |      0.759 | OK
Radix Sort       | O(n)       |              0 |           4000 |      0.056 | OK
Merge Sort       | O(n log n) |           8723 |           9976 |      0.119 | OK
Quick Sort       | O(n log n) |          10276 |           5181 |      0.102 | OK
Heap Sort        | O(n log n) |          16869 |           9107 |      0.083 | OK
```

## 10. Testing

```bash
# C99 tests compiled with -Werror -pedantic -fsanitize=address,undefined
make test-c

# Java 17 JUnit 5 suites + JaCoCo reports (target/site/jacoco/index.html)
make test-java
```

## 11. Roadmap

- Add two-pass label symbol table and `.DATA` directive support to `neander_assembler`.
- Add inline task-title editing and search filtering to the JavaFX `MainController` UI (backed by the existing `TaskRepository.updateTitle` method).
- Add automated SpotBugs / Checkstyle static analysis to the Maven CI matrix.

## 12. Known Limitations

- **Neander assembler:** Single-pass mnemonic-to-opcode assembler (numeric hex addresses `00`–`FF` only; symbolic labels are planned in the roadmap).
- **JavaFX GUI tests:** Automated JUnit 5 tests cover the `Task` model and `SqliteTaskDAO` persistence layer; interactive JavaFX window rendering (`App` / `MainController`) is validated manually rather than via headless TestFX.
- **Contact manager storage format:** Uses simple pipe-delimited UTF-8 text (`name|email|phone|birthday`) intended for educational C I/O rather than concurrent multi-process access.

## 13. Author & Transparency

**Elton Lima Araujo** — B.S. Information Systems student.  
[LinkedIn](https://www.linkedin.com/in/elton-lima-araujo/) · [Portfolio](https://portfolio-elton-araujo.vercel.app/) · [Email](mailto:eltonlimaaraujo@outlook.com)

*AI Assistance Note: AI coding tools were used as a development assistant during architectural refactoring, C99/Java unit test expansion, CI/JaCoCo configuration, and documentation. All engineering decisions, code reviews, and test validations were conducted and verified by the author.*

Licensed under the [MIT License](LICENSE).
