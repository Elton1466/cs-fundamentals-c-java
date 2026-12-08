#include "sorting_algorithms.h"

#include <inttypes.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

typedef struct {
    const char *name;
    const char *complexity;
    SortFn fn;
} SortEntry;

static const SortEntry ALGORITHMS[] = {
    {"Bubble Sort",    "O(n^2)",      sort_bubble},
    {"Selection Sort", "O(n^2)",      sort_selection},
    {"Insertion Sort", "O(n^2)",      sort_insertion},
    {"Radix Sort",     "O(n)",        sort_radix},
    {"Merge Sort",     "O(n log n)",  sort_merge},
    {"Quick Sort",     "O(n log n)",  sort_quick},
    {"Heap Sort",      "O(n log n)",  sort_heap}
};

static void fill_deterministic_random(int *arr, size_t n, unsigned int seed) {
    unsigned int state = seed;
    for (size_t i = 0; i < n; i++) {
        state = state * 1664525u + 1013904223u;
        arr[i] = (int)(state % 20001u) - 10000;
    }
}

static int run_benchmark_suite(size_t size) {
    int *dataset = (int *)malloc(size * sizeof(int));
    if (!dataset) {
        fprintf(stderr, "Error: failed to allocate %zu integers.\n", size);
        return 1;
    }
    fill_deterministic_random(dataset, size, 42u);

    printf("\nSorting Benchmark (N = %zu signed integers, range [-10000, 10000])\n", size);
    printf("%-16s | %-10s | %14s | %14s | %10s | %s\n",
           "Algorithm", "Time Avg", "Comparisons", "Writes/Swaps", "Time (ms)", "Verified");
    printf("---------------------------------------------------------------------------------------\n");

    size_t algo_count = sizeof(ALGORITHMS) / sizeof(ALGORITHMS[0]);
    for (size_t i = 0; i < algo_count; i++) {
        SortStats stats;
        int ok = sort_run_benchmark(ALGORITHMS[i].fn, dataset, size, &stats);
        printf("%-16s | %-10s | %14" PRIu64 " | %14" PRIu64 " | %10.3f | %s\n",
               ALGORITHMS[i].name,
               ALGORITHMS[i].complexity,
               stats.comparisons,
               stats.swaps,
               stats.elapsed_ms,
               ok ? "OK" : "FAIL");
        if (!ok) {
            free(dataset);
            return 1;
        }
    }

    free(dataset);
    return 0;
}

static void print_array(const int *arr, size_t n) {
    printf("[");
    for (size_t i = 0; i < n; i++) {
        printf("%s%d", i == 0 ? "" : ", ", arr[i]);
    }
    printf("]\n");
}

static void clear_stdin_line(void) {
    int ch;
    while ((ch = getchar()) != '\n' && ch != EOF) {
    }
}

int main(int argc, char *argv[]) {
    if (argc >= 2 && strcmp(argv[1], "--benchmark") == 0) {
        size_t size = 1000;
        if (argc >= 3) {
            long parsed = strtol(argv[2], NULL, 10);
            if (parsed > 0 && parsed <= 200000) {
                size = (size_t)parsed;
            }
        }
        return run_benchmark_suite(size);
    }

    if (argc >= 2 && (strcmp(argv[1], "-h") == 0 || strcmp(argv[1], "--help") == 0)) {
        printf("Usage:\n");
        printf("  %s --benchmark [N]   Run empirical sorting benchmark on N signed integers (default 1000)\n", argv[0]);
        printf("  %s                   Launch interactive sorting menu\n", argv[0]);
        return 0;
    }

    int sample[7] = {34, -7, 23, 32, 0, -62, 12};
    size_t algo_count = sizeof(ALGORITHMS) / sizeof(ALGORITHMS[0]);
    int choice = 0;

    do {
        printf("\n=== SORTING ALGORITHMS & BENCHMARKS ===\n");
        printf("Sample array: ");
        print_array(sample, 7);
        for (size_t i = 0; i < algo_count; i++) {
            printf("  %zu - %s (%s)\n", i + 1, ALGORITHMS[i].name, ALGORITHMS[i].complexity);
        }
        printf("  8 - Run empirical benchmark (N = 1000)\n");
        printf("  0 - Exit\n");
        printf("Choose an option: ");

        if (scanf("%d", &choice) != 1) {
            choice = -1;
        }
        clear_stdin_line();

        if (choice >= 1 && (size_t)choice <= algo_count) {
            int work[7];
            memcpy(work, sample, sizeof(sample));
            SortStats stats;
            ALGORITHMS[choice - 1].fn(work, 7, &stats);
            printf("Result (%s): ", ALGORITHMS[choice - 1].name);
            print_array(work, 7);
            printf("Comparisons: %" PRIu64 " | Writes/Swaps: %" PRIu64 "\n",
                   stats.comparisons, stats.swaps);
        } else if (choice == 8) {
            run_benchmark_suite(1000);
        } else if (choice != 0) {
            printf("Invalid option.\n");
        }
    } while (choice != 0);

    return 0;
}
