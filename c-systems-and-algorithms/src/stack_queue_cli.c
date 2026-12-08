#include "stack_queue_adt.h"

#include <stdio.h>

static void clear_stdin_line(void) {
    int ch;
    while ((ch = getchar()) != '\n' && ch != EOF) {
    }
}

static void print_queue(const IntQueue *queue) {
    printf("Queue (size=%zu): ", queue_size(queue));
    if (queue_is_empty(queue)) {
        printf("[empty]\n");
        return;
    }
    for (const IntNode *curr = queue->front; curr != NULL; curr = curr->next) {
        printf("[%d]%s", curr->value, curr->next ? " -> " : "\n");
    }
}

static void print_stack(const IntStack *stack) {
    printf("Stack (size=%zu):\n", stack_size(stack));
    if (stack_is_empty(stack)) {
        printf("  [empty]\n");
        return;
    }
    for (const IntNode *curr = stack->top; curr != NULL; curr = curr->next) {
        printf("  | %d |%s\n", curr->value, curr == stack->top ? " <- top" : "");
    }
}

static void queue_menu(IntQueue *queue) {
    int opt = 0;
    do {
        printf("\n--- DYNAMIC QUEUE (FIFO, O(1)) ---\n");
        printf("1 - Enqueue\n2 - Dequeue\n3 - Peek front\n4 - Search value\n5 - Display\n0 - Back\nOption: ");
        if (scanf("%d", &opt) != 1) opt = -1;
        clear_stdin_line();

        int val = 0;
        size_t pos = 0;
        switch (opt) {
            case 1:
                printf("Value to enqueue: ");
                if (scanf("%d", &val) == 1 && queue_enqueue(queue, val)) {
                    printf("Enqueued %d.\n", val);
                } else {
                    printf("Invalid value or allocation failure.\n");
                }
                clear_stdin_line();
                break;
            case 2:
                if (queue_dequeue(queue, &val)) {
                    printf("Dequeued %d.\n", val);
                } else {
                    printf("Queue is empty.\n");
                }
                break;
            case 3:
                if (queue_peek(queue, &val)) {
                    printf("Front value: %d\n", val);
                } else {
                    printf("Queue is empty.\n");
                }
                break;
            case 4:
                printf("Value to search: ");
                if (scanf("%d", &val) == 1) {
                    if (queue_find(queue, val, &pos)) {
                        printf("Found %d at index %zu.\n", val, pos);
                    } else {
                        printf("Value %d not found.\n", val);
                    }
                }
                clear_stdin_line();
                break;
            case 5:
                print_queue(queue);
                break;
            case 0:
                break;
            default:
                printf("Invalid option.\n");
                break;
        }
    } while (opt != 0);
}

static void stack_menu(IntStack *stack) {
    int opt = 0;
    do {
        printf("\n--- DYNAMIC STACK (LIFO, O(1)) ---\n");
        printf("1 - Push\n2 - Pop\n3 - Peek top\n4 - Display\n0 - Back\nOption: ");
        if (scanf("%d", &opt) != 1) opt = -1;
        clear_stdin_line();

        int val = 0;
        switch (opt) {
            case 1:
                printf("Value to push: ");
                if (scanf("%d", &val) == 1 && stack_push(stack, val)) {
                    printf("Pushed %d.\n", val);
                } else {
                    printf("Invalid value or allocation failure.\n");
                }
                clear_stdin_line();
                break;
            case 2:
                if (stack_pop(stack, &val)) {
                    printf("Popped %d.\n", val);
                } else {
                    printf("Stack is empty.\n");
                }
                break;
            case 3:
                if (stack_peek(stack, &val)) {
                    printf("Top value: %d\n", val);
                } else {
                    printf("Stack is empty.\n");
                }
                break;
            case 4:
                print_stack(stack);
                break;
            case 0:
                break;
            default:
                printf("Invalid option.\n");
                break;
        }
    } while (opt != 0);
}

int main(void) {
    IntQueue queue;
    IntStack stack;
    queue_init(&queue);
    stack_init(&stack);

    int opt = 0;
    do {
        printf("\n=== DYNAMIC STACK & QUEUE ADTs (C99) ===\n");
        printf("1 - Queue (FIFO)\n2 - Stack (LIFO)\n0 - Exit\nOption: ");
        if (scanf("%d", &opt) != 1) opt = -1;
        clear_stdin_line();

        if (opt == 1) {
            queue_menu(&queue);
        } else if (opt == 2) {
            stack_menu(&stack);
        } else if (opt != 0) {
            printf("Invalid option.\n");
        }
    } while (opt != 0);

    queue_destroy(&queue);
    stack_destroy(&stack);
    return 0;
}
