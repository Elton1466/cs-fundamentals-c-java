# C99 Systems & Algorithms

ISO C99 implementations compiled with `-Wall -Wextra -std=c99 -O2`:

| Binary | Source | Description |
| :--- | :--- | :--- |
| `build/neander_assembler` | [neander_assembler.c](src/neander_assembler.c) | Two-pass assembler translating Neander mnemonics into `.mem` machine-code binaries |
| `build/sorting_benchmarks` | [sorting_benchmarks.c](src/sorting_benchmarks.c) | Empirical comparison of 6 sorting algorithms (Bubble, Selection, Insertion, Shell, Merge, Quick) |
| `build/stack_queue_adt` | [stack_queue_adt.c](src/stack_queue_adt.c) | Dynamic pointer-based Stack (LIFO) and Queue (FIFO) abstract data types |
| `build/contact_manager` | [contact_manager.c](src/contact_manager.c) | File-persisted contact book with CRUD operations and search |

```bash
make
./build/neander_assembler
make clean
```
