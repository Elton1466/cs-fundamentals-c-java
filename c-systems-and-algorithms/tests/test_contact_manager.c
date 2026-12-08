#include "contact_manager.h"

#include <assert.h>
#include <stdio.h>
#include <string.h>

static void test_crud_search_and_sorting(void) {
    ContactBook book;
    contact_book_init(&book);

    Contact invalid = {"   ", "x@y.com", "123", "2000-01-01"};
    assert(contact_book_add(&book, &invalid) == 0);

    Contact c1 = {"Zelda", "zelda@example.com", "11-90000-0001", "1995-05-10"};
    Contact c2 = {"Alice Smith", "alice@example.com", "11-90000-0002", "1998-03-20"};
    Contact c3 = {"Bob Anderson", "bob@example.com", "11-90000-0003", "1992-11-01"};

    assert(contact_book_add(&book, &c1) == 1);
    assert(contact_book_add(&book, &c2) == 1);
    assert(contact_book_add(&book, &c3) == 1);
    assert(book.count == 3);

    contact_book_sort_by_name(&book);
    assert(strcmp(book.items[0].name, "Alice Smith") == 0);
    assert(strcmp(book.items[1].name, "Bob Anderson") == 0);
    assert(strcmp(book.items[2].name, "Zelda") == 0);

    size_t idx = 0;
    assert(contact_book_find_exact(&book, "alice smith", &idx) == 1);
    assert(idx == 0);

    size_t matches[8];
    assert(contact_book_search_partial(&book, "ander", matches, 8) == 1);
    assert(strcmp(book.items[matches[0]].name, "Bob Anderson") == 0);

    Contact updated = {"Alice Johnson", "alice.j@example.com", "11-99999-9999", "1998-03-20"};
    assert(contact_book_update(&book, "Alice Smith", &updated) == 1);
    assert(contact_book_find_exact(&book, "Alice Johnson", &idx) == 1);

    assert(contact_book_remove(&book, "Zelda") == 1);
    assert(book.count == 2);
    assert(contact_book_remove(&book, "Nonexistent") == 0);

    contact_book_destroy(&book);
}

static void test_bidirectional_persistence(void) {
    const char *path = "/tmp/test_contacts_roundtrip.txt";
    ContactBook book;
    contact_book_init(&book);

    Contact c1 = {"Ada Lovelace", "ada@calc.org", "+44 1234", "1815-12-10"};
    Contact c2 = {"Alan Turing", "alan@bletchley.org", "+44 5678", "1912-06-23"};
    assert(contact_book_add(&book, &c1) == 1);
    assert(contact_book_add(&book, &c2) == 1);
    assert(contact_book_save_file(&book, path) == 1);
    contact_book_destroy(&book);

    ContactBook reloaded;
    contact_book_init(&reloaded);
    assert(contact_book_load_file(&reloaded, path) == 1);
    assert(reloaded.count == 2);
    assert(strcmp(reloaded.items[0].name, "Ada Lovelace") == 0);
    assert(strcmp(reloaded.items[1].email, "alan@bletchley.org") == 0);

    contact_book_destroy(&reloaded);
    remove(path);
}

int main(void) {
    test_crud_search_and_sorting();
    test_bidirectional_persistence();
    printf("[PASS] test_contact_manager\n");
    return 0;
}
