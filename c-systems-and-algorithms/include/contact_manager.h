#ifndef CONTACT_MANAGER_H
#define CONTACT_MANAGER_H

#include <stddef.h>

#define CONTACT_NAME_MAX 100
#define CONTACT_EMAIL_MAX 100
#define CONTACT_PHONE_MAX 24
#define CONTACT_BIRTHDAY_MAX 16

typedef struct {
    char name[CONTACT_NAME_MAX];
    char email[CONTACT_EMAIL_MAX];
    char phone[CONTACT_PHONE_MAX];
    char birthday[CONTACT_BIRTHDAY_MAX];
} Contact;

typedef struct {
    Contact *items;
    size_t count;
    size_t capacity;
} ContactBook;

void contact_book_init(ContactBook *book);
void contact_book_destroy(ContactBook *book);

int contact_book_add(ContactBook *book, const Contact *contact);
int contact_book_find_exact(const ContactBook *book, const char *name, size_t *out_index);
size_t contact_book_search_partial(const ContactBook *book, const char *query,
                                   size_t *out_indices, size_t max_results);
int contact_book_update(ContactBook *book, const char *existing_name, const Contact *updated);
int contact_book_remove(ContactBook *book, const char *name);
void contact_book_sort_by_name(ContactBook *book);

/* Bidirectional pipe-delimited persistence (load + save). */
int contact_book_save_file(const ContactBook *book, const char *path);
int contact_book_load_file(ContactBook *book, const char *path);

#endif /* CONTACT_MANAGER_H */
