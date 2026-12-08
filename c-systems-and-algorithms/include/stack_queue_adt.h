#ifndef STACK_QUEUE_ADT_H
#define STACK_QUEUE_ADT_H

#include <stddef.h>

typedef struct IntNode {
    int value;
    struct IntNode *next;
} IntNode;

/* Dynamic heap-allocated LIFO Stack with O(1) push/pop/peek. */
typedef struct {
    IntNode *top;
    size_t size;
} IntStack;

/* Dynamic heap-allocated FIFO Queue with O(1) enqueue/dequeue/peek. */
typedef struct {
    IntNode *front;
    IntNode *rear;
    size_t size;
} IntQueue;

void stack_init(IntStack *stack);
void stack_destroy(IntStack *stack);
int stack_is_empty(const IntStack *stack);
size_t stack_size(const IntStack *stack);
int stack_push(IntStack *stack, int value);
int stack_pop(IntStack *stack, int *out_value);
int stack_peek(const IntStack *stack, int *out_value);

void queue_init(IntQueue *queue);
void queue_destroy(IntQueue *queue);
int queue_is_empty(const IntQueue *queue);
size_t queue_size(const IntQueue *queue);
int queue_enqueue(IntQueue *queue, int value);
int queue_dequeue(IntQueue *queue, int *out_value);
int queue_peek(const IntQueue *queue, int *out_value);
int queue_find(const IntQueue *queue, int target, size_t *out_position);

#endif /* STACK_QUEUE_ADT_H */
