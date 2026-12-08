#include "sorting_algorithms.h"

#include <assert.h>
#include <limits.h>
#include <stdio.h>
#include <string.h>

static void assert_all_algorithms_sort(const int *input, size_t n) {
    SortFn algos[] = {
        sort_bubble, sort_selection, sort_insertion,
        sort_radix, sort_merge, sort_quick, sort_heap
    };
    size_t count = sizeof(algos) / sizeof(algos[0]);

    int reference[32];
    assert(n <= 32);

    for (size_t i = 0; i < count; i++) {
        int work[32];
        if (n > 0) {
            memcpy(work, input, n * sizeof(int));
        }
        SortStats stats;
        algos[i](work, n, &stats);
        assert(sort_is_sorted(work, n) == 1);
        if (i == 0) {
            if (n > 0) memcpy(reference, work, n * sizeof(int));
        } else if (n > 0) {
            assert(memcmp(work, reference, n * sizeof(int)) == 0);
        }
    }
}

static void test_mixed_negatives_and_extremes(void) {
    /* Regression test: legacy radixSort failed completely on negatives and INT_MAX/INT_MIN. */
    int mixed[] = {-50, 12, -3, 0, 23, -100, 7, 12, -50};
    assert_all_algorithms_sort(mixed, sizeof(mixed) / sizeof(mixed[0]));

    int all_neg[] = {-50, -12, -3, -99, -23, -100, -7};
    assert_all_algorithms_sort(all_neg, sizeof(all_neg) / sizeof(all_neg[0]));

    int extremes[] = {INT_MAX, 0, INT_MIN, -1, 1, 1000000000, -1000000000};
    assert_all_algorithms_sort(extremes, sizeof(extremes) / sizeof(extremes[0]));
}

static void test_edge_cases_empty_single_sorted_reverse(void) {
    int empty_dummy[1] = {0};
    assert_all_algorithms_sort(empty_dummy, 0);

    int single[] = {42};
    assert_all_algorithms_sort(single, 1);

    int sorted[] = {-10, -5, 0, 5, 10};
    assert_all_algorithms_sort(sorted, 5);

    int reverse[] = {10, 5, 0, -5, -10};
    assert_all_algorithms_sort(reverse, 5);
}

static void test_benchmark_runner_helper(void) {
    int data[] = {9, -4, 3, 7, -1, 0, 2, 8};
    SortStats stats;
    assert(sort_run_benchmark(sort_quick, data, 8, &stats) == 1);
    assert(stats.comparisons > 0);
    assert(stats.elapsed_ms >= 0.0);
}

int main(void) {
    test_mixed_negatives_and_extremes();
    test_edge_cases_empty_single_sorted_reverse();
    test_benchmark_runner_helper();
    printf("[PASS] test_sorting_algorithms\n");
    return 0;
}
