#include "sorting_algorithms.h"

#include <stdlib.h>
#include <string.h>
#include <time.h>

static void reset_stats(SortStats *stats) {
    if (stats) {
        stats->comparisons = 0;
        stats->swaps = 0;
        stats->elapsed_ms = 0.0;
    }
}

static void swap_ints(int *a, int *b, SortStats *stats) {
    int tmp = *a;
    *a = *b;
    *b = tmp;
    if (stats) {
        stats->swaps++;
    }
}

int sort_is_sorted(const int *arr, size_t n) {
    if (!arr || n < 2) {
        return 1;
    }
    for (size_t i = 1; i < n; i++) {
        if (arr[i - 1] > arr[i]) {
            return 0;
        }
    }
    return 1;
}

void sort_bubble(int *arr, size_t n, SortStats *stats) {
    reset_stats(stats);
    if (!arr || n < 2) {
        return;
    }
    for (size_t i = 0; i < n - 1; i++) {
        int swapped = 0;
        for (size_t j = 0; j < n - i - 1; j++) {
            if (stats) stats->comparisons++;
            if (arr[j] > arr[j + 1]) {
                swap_ints(&arr[j], &arr[j + 1], stats);
                swapped = 1;
            }
        }
        if (!swapped) {
            break;
        }
    }
}

void sort_selection(int *arr, size_t n, SortStats *stats) {
    reset_stats(stats);
    if (!arr || n < 2) {
        return;
    }
    for (size_t i = 0; i < n - 1; i++) {
        size_t min_idx = i;
        for (size_t j = i + 1; j < n; j++) {
            if (stats) stats->comparisons++;
            if (arr[j] < arr[min_idx]) {
                min_idx = j;
            }
        }
        if (min_idx != i) {
            swap_ints(&arr[i], &arr[min_idx], stats);
        }
    }
}

void sort_insertion(int *arr, size_t n, SortStats *stats) {
    reset_stats(stats);
    if (!arr || n < 2) {
        return;
    }
    for (size_t i = 1; i < n; i++) {
        int key = arr[i];
        size_t j = i;
        while (j > 0) {
            if (stats) stats->comparisons++;
            if (arr[j - 1] > key) {
                arr[j] = arr[j - 1];
                if (stats) stats->swaps++;
                j--;
            } else {
                break;
            }
        }
        arr[j] = key;
    }
}

/*
 * LSD base-256 Radix Sort supporting ALL 32-bit signed integers (including negatives
 * and INT32_MIN) via sign-bit flipping to unsigned order with zero signed overflow.
 */
void sort_radix(int *arr, size_t n, SortStats *stats) {
    reset_stats(stats);
    if (!arr || n < 2) {
        return;
    }

    uint32_t *keys = (uint32_t *)malloc(n * sizeof(uint32_t));
    uint32_t *buf = (uint32_t *)malloc(n * sizeof(uint32_t));
    if (!keys || !buf) {
        free(keys);
        free(buf);
        return;
    }

    for (size_t i = 0; i < n; i++) {
        keys[i] = ((uint32_t)(int32_t)arr[i]) ^ 0x80000000u;
    }

    for (unsigned int shift = 0; shift < 32; shift += 8) {
        size_t count[256] = {0};
        for (size_t i = 0; i < n; i++) {
            count[(keys[i] >> shift) & 0xFFu]++;
        }
        for (size_t i = 1; i < 256; i++) {
            count[i] += count[i - 1];
        }
        for (size_t i = n; i > 0; i--) {
            uint32_t k = keys[i - 1];
            unsigned int bucket = (k >> shift) & 0xFFu;
            buf[--count[bucket]] = k;
            if (stats) stats->swaps++;
        }
        uint32_t *tmp = keys;
        keys = buf;
        buf = tmp;
    }

    for (size_t i = 0; i < n; i++) {
        arr[i] = (int)(int32_t)(keys[i] ^ 0x80000000u);
    }

    free(keys);
    free(buf);
}

static void merge_ranges(int *arr, int *aux, size_t left, size_t mid, size_t right, SortStats *stats) {
    size_t i = left;
    size_t j = mid + 1;
    size_t k = left;

    while (i <= mid && j <= right) {
        if (stats) stats->comparisons++;
        if (arr[i] <= arr[j]) {
            aux[k++] = arr[i++];
        } else {
            aux[k++] = arr[j++];
        }
        if (stats) stats->swaps++;
    }
    while (i <= mid) {
        aux[k++] = arr[i++];
        if (stats) stats->swaps++;
    }
    while (j <= right) {
        aux[k++] = arr[j++];
        if (stats) stats->swaps++;
    }
    for (size_t idx = left; idx <= right; idx++) {
        arr[idx] = aux[idx];
    }
}

static void merge_sort_rec(int *arr, int *aux, size_t left, size_t right, SortStats *stats) {
    if (left >= right) {
        return;
    }
    size_t mid = left + (right - left) / 2;
    merge_sort_rec(arr, aux, left, mid, stats);
    merge_sort_rec(arr, aux, mid + 1, right, stats);
    merge_ranges(arr, aux, left, mid, right, stats);
}

void sort_merge(int *arr, size_t n, SortStats *stats) {
    reset_stats(stats);
    if (!arr || n < 2) {
        return;
    }
    int *aux = (int *)malloc(n * sizeof(int));
    if (!aux) {
        return;
    }
    merge_sort_rec(arr, aux, 0, n - 1, stats);
    free(aux);
}

static size_t quick_partition(int *arr, size_t low, size_t high, SortStats *stats) {
    /* Median-of-three pivot avoids O(n^2) worst case on sorted/reverse inputs. */
    size_t mid = low + (high - low) / 2;
    if (arr[mid] < arr[low]) swap_ints(&arr[low], &arr[mid], stats);
    if (arr[high] < arr[low]) swap_ints(&arr[low], &arr[high], stats);
    if (arr[mid] < arr[high]) swap_ints(&arr[mid], &arr[high], stats);

    int pivot = arr[high];
    size_t store = low;
    for (size_t j = low; j < high; j++) {
        if (stats) stats->comparisons++;
        if (arr[j] < pivot) {
            if (store != j) {
                swap_ints(&arr[store], &arr[j], stats);
            }
            store++;
        }
    }
    if (store != high) {
        swap_ints(&arr[store], &arr[high], stats);
    }
    return store;
}

static void quick_sort_rec(int *arr, size_t low, size_t high, SortStats *stats) {
    if (low >= high) {
        return;
    }
    size_t pivot_idx = quick_partition(arr, low, high, stats);
    if (pivot_idx > 0) {
        quick_sort_rec(arr, low, pivot_idx - 1, stats);
    }
    quick_sort_rec(arr, pivot_idx + 1, high, stats);
}

void sort_quick(int *arr, size_t n, SortStats *stats) {
    reset_stats(stats);
    if (!arr || n < 2) {
        return;
    }
    quick_sort_rec(arr, 0, n - 1, stats);
}

static void sift_down(int *arr, size_t n, size_t root, SortStats *stats) {
    while (1) {
        size_t largest = root;
        size_t left = 2 * root + 1;
        size_t right = 2 * root + 2;

        if (left < n) {
            if (stats) stats->comparisons++;
            if (arr[left] > arr[largest]) {
                largest = left;
            }
        }
        if (right < n) {
            if (stats) stats->comparisons++;
            if (arr[right] > arr[largest]) {
                largest = right;
            }
        }
        if (largest == root) {
            break;
        }
        swap_ints(&arr[root], &arr[largest], stats);
        root = largest;
    }
}

void sort_heap(int *arr, size_t n, SortStats *stats) {
    reset_stats(stats);
    if (!arr || n < 2) {
        return;
    }
    for (size_t i = n / 2; i > 0; i--) {
        sift_down(arr, n, i - 1, stats);
    }
    for (size_t end = n - 1; end > 0; end--) {
        swap_ints(&arr[0], &arr[end], stats);
        sift_down(arr, end, 0, stats);
    }
}

int sort_run_benchmark(SortFn fn, const int *input, size_t n, SortStats *out_stats) {
    if (!fn || (!input && n > 0)) {
        return 0;
    }
    int *copy = NULL;
    if (n > 0) {
        copy = (int *)malloc(n * sizeof(int));
        if (!copy) {
            return 0;
        }
        memcpy(copy, input, n * sizeof(int));
    }

    SortStats local;
    reset_stats(&local);

    clock_t start = clock();
    fn(copy, n, &local);
    clock_t end = clock();
    local.elapsed_ms = ((double)(end - start) * 1000.0) / (double)CLOCKS_PER_SEC;

    int ok = sort_is_sorted(copy, n);
    free(copy);

    if (out_stats) {
        *out_stats = local;
    }
    return ok;
}
