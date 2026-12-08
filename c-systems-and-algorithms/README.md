# C99 Systems & Algorithms

Modular ISO C99 libraries (`include/*.h` + `src/*.c`) and CLI tools compiled with `-std=c99 -Wall -Wextra -Werror -Wpedantic -Wshadow -Wstrict-prototypes` and verified with `<assert.h>` unit tests under AddressSanitizer + UndefinedBehaviorSanitizer (`-fsanitize=address,undefined`).

| Binary | Library / CLI | Description |
| :--- | :--- | :--- |
| `build/neander_assembler` | [neander_assembler.h](include/neander_assembler.h) · [neander_assembler.c](src/neander_assembler.c) | Single-pass table-driven Neander assembler emitting endian-safe 516-byte `.mem` images with line-level syntax errors |
| `build/sorting_benchmarks` | [sorting_algorithms.h](include/sorting_algorithms.h) · [sorting_algorithms.c](src/sorting_algorithms.c) | 7 sorting algorithms (Bubble, Selection, Insertion, signed-safe base-256 Radix, Merge, median-of-three Quick, Heap) with `--benchmark [N]` empirical metrics |
| `build/stack_queue_adt` | [stack_queue_adt.h](include/stack_queue_adt.h) · [stack_queue_adt.c](src/stack_queue_adt.c) | Dynamic heap-allocated linked-list Stack (LIFO) and Queue (FIFO) with $O(1)$ push/pop/enqueue/dequeue |
| `build/contact_manager` | [contact_manager.h](include/contact_manager.h) · [contact_manager.c](src/contact_manager.c) | Dynamic contact book with CRUD, case-insensitive exact/partial search, `qsort` sorting, and bidirectional pipe-delimited persistence |

```bash
# Build all binaries
make all

# Run all 4 test suites under ASan + UBSan
make test

# Run empirical sorting benchmark (N = 1000 signed integers)
make benchmark

# Assemble sample Neander program into 516-byte binary image
./build/neander_assembler examples/sum.asm prog1.mem
```
