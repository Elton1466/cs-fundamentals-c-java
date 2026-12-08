#include "stack_queue_adt.h"

#include <assert.h>
#include <stdio.h>

static void test_dynamic_stack_lifo_beyond_10_elements(void) {
    IntStack s;
    stack_init(&s);
    assert(stack_is_empty(&s) == 1);
    assert(stack_size(&s) == 0);

    int out = 0;
    assert(stack_pop(&s, &out) == 0);
    assert(stack_peek(&s, &out) == 0);

    /* Push 50 items to verify dynamic allocation beyond legacy N=10 static cap. */
    for (int i = 0; i < 50; i++) {
        assert(stack_push(&s, i * 10) == 1);
    }
    assert(stack_size(&s) == 50);
    assert(stack_peek(&s, &out) == 1 && out == 490);

    for (int i = 49; i >= 0; i--) {
        assert(stack_pop(&s, &out) == 1);
        assert(out == i * 10);
    }
    assert(stack_is_empty(&s) == 1);
    stack_destroy(&s);
}

static void test_dynamic_queue_fifo_and_search(void) {
    IntQueue q;
    queue_init(&q);
    assert(queue_is_empty(&q) == 1);

    int out = 0;
    assert(queue_dequeue(&q, &out) == 0);

    for (int i = 1; i <= 30; i++) {
        assert(queue_enqueue(&q, i * 5) == 1);
    }
    assert(queue_size(&q) == 30);
    assert(queue_peek(&q, &out) == 1 && out == 5);

    size_t pos = 0;
    assert(queue_find(&q, 50, &pos) == 1 && pos == 9);
    assert(queue_find(&q, 9999, &pos) == 0);

    for (int i = 1; i <= 30; i++) {
        assert(queue_dequeue(&q, &out) == 1);
        assert(out == i * 5);
    }
    assert(queue_is_empty(&q) == 1);

    /* Enqueue again after draining to verify rear pointer reset properly. */
    assert(queue_enqueue(&q, 777) == 1);
    assert(queue_peek(&q, &out) == 1 && out == 777);
    queue_destroy(&q);
}

int main(void) {
    test_dynamic_stack_lifo_beyond_10_elements();
    test_dynamic_queue_fifo_and_search();
    printf("[PASS] test_stack_queue_adt\n");
    return 0;
}
