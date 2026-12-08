#ifndef SORTING_ALGORITHMS_H
#define SORTING_ALGORITHMS_H

#include <stddef.h>
#include <stdint.h>

typedef struct {
    uint64_t comparisons;
    uint64_t swaps;
    double elapsed_ms;
} SortStats;

typedef void (*SortFn)(int *arr, size_t n, SortStats *stats);

void sort_bubble(int *arr, size_t n, SortStats *stats);
void sort_selection(int *arr, size_t n, SortStats *stats);
void sort_insertion(int *arr, size_t n, SortStats *stats);
void sort_radix(int *arr, size_t n, SortStats *stats);
void sort_merge(int *arr, size_t n, SortStats *stats);
void sort_quick(int *arr, size_t n, SortStats *stats);
void sort_heap(int *arr, size_t n, SortStats *stats);

/**
 * Verify whether an integer array is sorted in non-decreasing order.
 * Returns 1 if sorted, 0 otherwise.
 */
int sort_is_sorted(const int *arr, size_t n);

/**
 * Benchmark a sorting algorithm on a copy of the input array and fill stats.
 * Returns 1 on success (allocation ok and output sorted), 0 on failure.
 */
int sort_run_benchmark(SortFn fn, const int *input, size_t n, SortStats *out_stats);

#endif /* SORTING_ALGORITHMS_H */
