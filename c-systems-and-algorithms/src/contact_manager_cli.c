#include "contact_manager.h"

#include <stdio.h>
#include <string.h>

#define DEFAULT_CONTACTS_FILE "contacts.txt"

static void read_field_safe(const char *prompt, char *buf, size_t size) {
    printf("%s", prompt);
    if (!fgets(buf, (int)size, stdin)) {
        buf[0] = '\0';
        return;
    }
    /* Drain leftover characters if input exceeded buffer so next prompt isn't corrupted. */
    if (strchr(buf, '\n') == NULL) {
        int ch;
        while ((ch = getchar()) != '\n' && ch != EOF) {
        }
    }
    buf[strcspn(buf, "\r\n")] = '\0';
}

static void print_contact(const Contact *c) {
    printf("Name    : %s\n", c->name);
    printf("Email   : %s\n", c->email);
    printf("Phone   : %s\n", c->phone);
    printf("Birthday: %s\n", c->birthday);
    printf("----------------------------------------\n");
}

int main(int argc, char *argv[]) {
    const char *storage_path = (argc >= 2) ? argv[1] : DEFAULT_CONTACTS_FILE;

    ContactBook book;
    contact_book_init(&book);
    if (contact_book_load_file(&book, storage_path)) {
        printf("Loaded %zu existing contacts from '%s'.\n", book.count, storage_path);
    }

    int opt = 0;
    do {
        printf("\n=== CONTACT MANAGER (C99) ===\n");
        printf("1 - Add contact\n");
        printf("2 - Update contact\n");
        printf("3 - Remove contact\n");
        printf("4 - Find exact by name\n");
        printf("5 - Search partial (case-insensitive)\n");
        printf("6 - List all sorted (A-Z)\n");
        printf("0 - Save & Exit\n");
        printf("Option: ");

        char opt_buf[16];
        read_field_safe("", opt_buf, sizeof(opt_buf));
        opt = (sscanf(opt_buf, "%d", &opt) == 1) ? opt : -1;

        if (opt == 1) {
            Contact c;
            read_field_safe("Name: ", c.name, sizeof(c.name));
            read_field_safe("Email: ", c.email, sizeof(c.email));
            read_field_safe("Phone: ", c.phone, sizeof(c.phone));
            read_field_safe("Birthday (YYYY-MM-DD): ", c.birthday, sizeof(c.birthday));
            if (contact_book_add(&book, &c)) {
                printf("Contact added.\n");
            } else {
                printf("Error: contact name cannot be empty.\n");
            }
        } else if (opt == 2) {
            char target[CONTACT_NAME_MAX];
            read_field_safe("Existing contact name: ", target, sizeof(target));
            Contact updated;
            read_field_safe("New Name: ", updated.name, sizeof(updated.name));
            read_field_safe("New Email: ", updated.email, sizeof(updated.email));
            read_field_safe("New Phone: ", updated.phone, sizeof(updated.phone));
            read_field_safe("New Birthday: ", updated.birthday, sizeof(updated.birthday));
            if (contact_book_update(&book, target, &updated)) {
                printf("Contact updated.\n");
            } else {
                printf("Contact not found or invalid name.\n");
            }
        } else if (opt == 3) {
            char target[CONTACT_NAME_MAX];
            read_field_safe("Contact name to remove: ", target, sizeof(target));
            if (contact_book_remove(&book, target)) {
                printf("Contact removed.\n");
            } else {
                printf("Contact not found.\n");
            }
        } else if (opt == 4) {
            char target[CONTACT_NAME_MAX];
            size_t idx = 0;
            read_field_safe("Exact name: ", target, sizeof(target));
            if (contact_book_find_exact(&book, target, &idx)) {
                print_contact(&book.items[idx]);
            } else {
                printf("Contact not found.\n");
            }
        } else if (opt == 5) {
            char query[CONTACT_NAME_MAX];
            size_t matches[64];
            read_field_safe("Search query: ", query, sizeof(query));
            size_t total = contact_book_search_partial(&book, query, matches, 64);
            if (total == 0) {
                printf("No matching contacts.\n");
            } else {
                size_t shown = total < 64 ? total : 64;
                for (size_t i = 0; i < shown; i++) {
                    print_contact(&book.items[matches[i]]);
                }
            }
        } else if (opt == 6) {
            contact_book_sort_by_name(&book);
            if (book.count == 0) {
                printf("Contact book is empty.\n");
            } else {
                for (size_t i = 0; i < book.count; i++) {
                    print_contact(&book.items[i]);
                }
            }
        } else if (opt == 0) {
            if (contact_book_save_file(&book, storage_path)) {
                printf("Saved %zu contacts to '%s'. Goodbye!\n", book.count, storage_path);
            } else {
                fprintf(stderr, "Error saving contacts to '%s'.\n", storage_path);
            }
        } else {
            printf("Invalid option.\n");
        }
    } while (opt != 0);

    contact_book_destroy(&book);
    return 0;
}
