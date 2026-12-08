#include "stack_queue_adt.h"

#include <stdlib.h>

void stack_init(IntStack *stack) {
    if (!stack) return;
    stack->top = NULL;
    stack->size = 0;
}

void stack_destroy(IntStack *stack) {
    if (!stack) return;
    IntNode *curr = stack->top;
    while (curr) {
        IntNode *next = curr->next;
        free(curr);
        curr = next;
    }
    stack->top = NULL;
    stack->size = 0;
}

int stack_is_empty(const IntStack *stack) {
    return (!stack || stack->size == 0) ? 1 : 0;
}

size_t stack_size(const IntStack *stack) {
    return stack ? stack->size : 0;
}

int stack_push(IntStack *stack, int value) {
    if (!stack) return 0;
    IntNode *node = (IntNode *)malloc(sizeof(IntNode));
    if (!node) return 0;
    node->value = value;
    node->next = stack->top;
    stack->top = node;
    stack->size++;
    return 1;
}

int stack_pop(IntStack *stack, int *out_value) {
    if (!stack || !stack->top) return 0;
    IntNode *node = stack->top;
    if (out_value) {
        *out_value = node->value;
    }
    stack->top = node->next;
    free(node);
    stack->size--;
    return 1;
}

int stack_peek(const IntStack *stack, int *out_value) {
    if (!stack || !stack->top || !out_value) return 0;
    *out_value = stack->top->value;
    return 1;
}

void queue_init(IntQueue *queue) {
    if (!queue) return;
    queue->front = NULL;
    queue->rear = NULL;
    queue->size = 0;
}

void queue_destroy(IntQueue *queue) {
    if (!queue) return;
    IntNode *curr = queue->front;
    while (curr) {
        IntNode *next = curr->next;
        free(curr);
        curr = next;
    }
    queue->front = NULL;
    queue->rear = NULL;
    queue->size = 0;
}

int queue_is_empty(const IntQueue *queue) {
    return (!queue || queue->size == 0) ? 1 : 0;
}

size_t queue_size(const IntQueue *queue) {
    return queue ? queue->size : 0;
}

int queue_enqueue(IntQueue *queue, int value) {
    if (!queue) return 0;
    IntNode *node = (IntNode *)malloc(sizeof(IntNode));
    if (!node) return 0;
    node->value = value;
    node->next = NULL;

    if (queue->rear) {
        queue->rear->next = node;
    } else {
        queue->front = node;
    }
    queue->rear = node;
    queue->size++;
    return 1;
}

int queue_dequeue(IntQueue *queue, int *out_value) {
    if (!queue || !queue->front) return 0;
    IntNode *node = queue->front;
    if (out_value) {
        *out_value = node->value;
    }
    queue->front = node->next;
    if (!queue->front) {
        queue->rear = NULL;
    }
    free(node);
    queue->size--;
    return 1;
}

int queue_peek(const IntQueue *queue, int *out_value) {
    if (!queue || !queue->front || !out_value) return 0;
    *out_value = queue->front->value;
    return 1;
}

int queue_find(const IntQueue *queue, int target, size_t *out_position) {
    if (!queue) return 0;
    size_t pos = 0;
    for (const IntNode *curr = queue->front; curr != NULL; curr = curr->next) {
        if (curr->value == target) {
            if (out_position) {
                *out_position = pos;
            }
            return 1;
        }
        pos++;
    }
    return 0;
}
