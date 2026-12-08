#include "contact_manager.h"

#include <ctype.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

static int is_blank_str(const char *str) {
    if (!str) return 1;
    for (size_t i = 0; str[i] != '\0'; i++) {
        if (!isspace((unsigned char)str[i])) {
            return 0;
        }
    }
    return 1;
}

static void copy_sanitized(char *dst, size_t dst_size, const char *src) {
    if (!dst || dst_size == 0) return;
    if (!src) {
        dst[0] = '\0';
        return;
    }
    size_t j = 0;
    for (size_t i = 0; src[i] != '\0' && j + 1 < dst_size; i++) {
        char ch = src[i];
        if (ch == '\r' || ch == '\n') {
            continue;
        }
        /* Replace delimiter '|' so pipe-delimited persistence stays unambiguous. */
        dst[j++] = (ch == '|') ? '/' : ch;
    }
    dst[j] = '\0';
}

static int str_case_equal(const char *a, const char *b) {
    if (!a || !b) return 0;
    while (*a && *b) {
        if (tolower((unsigned char)*a) != tolower((unsigned char)*b)) {
            return 0;
        }
        a++;
        b++;
    }
    return (*a == '\0' && *b == '\0') ? 1 : 0;
}

static int str_case_contains(const char *haystack, const char *needle) {
    if (!haystack || !needle) return 0;
    if (needle[0] == '\0') return 1;

    size_t needle_len = strlen(needle);
    for (size_t i = 0; haystack[i] != '\0'; i++) {
        size_t j = 0;
        while (j < needle_len && haystack[i + j] != '\0' &&
               tolower((unsigned char)haystack[i + j]) == tolower((unsigned char)needle[j])) {
            j++;
        }
        if (j == needle_len) {
            return 1;
        }
    }
    return 0;
}

static int compare_contacts_by_name(const void *lhs, const void *rhs) {
    const Contact *a = (const Contact *)lhs;
    const Contact *b = (const Contact *)rhs;
    const unsigned char *pa = (const unsigned char *)a->name;
    const unsigned char *pb = (const unsigned char *)b->name;
    while (*pa && *pb) {
        int ca = tolower(*pa);
        int cb = tolower(*pb);
        if (ca != cb) {
            return ca - cb;
        }
        pa++;
        pb++;
    }
    return tolower(*pa) - tolower(*pb);
}

void contact_book_init(ContactBook *book) {
    if (!book) return;
    book->items = NULL;
    book->count = 0;
    book->capacity = 0;
}

void contact_book_destroy(ContactBook *book) {
    if (!book) return;
    free(book->items);
    book->items = NULL;
    book->count = 0;
    book->capacity = 0;
}

static int ensure_capacity(ContactBook *book, size_t min_capacity) {
    if (book->capacity >= min_capacity) {
        return 1;
    }
    size_t new_cap = book->capacity == 0 ? 16u : book->capacity * 2u;
    if (new_cap < min_capacity) {
        new_cap = min_capacity;
    }
    Contact *grown = (Contact *)realloc(book->items, new_cap * sizeof(Contact));
    if (!grown) {
        return 0;
    }
    book->items = grown;
    book->capacity = new_cap;
    return 1;
}

int contact_book_add(ContactBook *book, const Contact *contact) {
    if (!book || !contact || is_blank_str(contact->name)) {
        return 0;
    }
    if (!ensure_capacity(book, book->count + 1)) {
        return 0;
    }
    Contact clean;
    copy_sanitized(clean.name, sizeof(clean.name), contact->name);
    copy_sanitized(clean.email, sizeof(clean.email), contact->email);
    copy_sanitized(clean.phone, sizeof(clean.phone), contact->phone);
    copy_sanitized(clean.birthday, sizeof(clean.birthday), contact->birthday);

    book->items[book->count++] = clean;
    return 1;
}

int contact_book_find_exact(const ContactBook *book, const char *name, size_t *out_index) {
    if (!book || !name) return 0;
    for (size_t i = 0; i < book->count; i++) {
        if (str_case_equal(book->items[i].name, name)) {
            if (out_index) {
                *out_index = i;
            }
            return 1;
        }
    }
    return 0;
}

size_t contact_book_search_partial(const ContactBook *book, const char *query,
                                   size_t *out_indices, size_t max_results) {
    if (!book || !query) return 0;
    size_t found = 0;
    for (size_t i = 0; i < book->count; i++) {
        if (str_case_contains(book->items[i].name, query)) {
            if (out_indices && found < max_results) {
                out_indices[found] = i;
            }
            found++;
        }
    }
    return found;
}

int contact_book_update(ContactBook *book, const char *existing_name, const Contact *updated) {
    if (!book || !existing_name || !updated || is_blank_str(updated->name)) {
        return 0;
    }
    size_t idx = 0;
    if (!contact_book_find_exact(book, existing_name, &idx)) {
        return 0;
    }
    copy_sanitized(book->items[idx].name, sizeof(book->items[idx].name), updated->name);
    copy_sanitized(book->items[idx].email, sizeof(book->items[idx].email), updated->email);
    copy_sanitized(book->items[idx].phone, sizeof(book->items[idx].phone), updated->phone);
    copy_sanitized(book->items[idx].birthday, sizeof(book->items[idx].birthday), updated->birthday);
    return 1;
}

int contact_book_remove(ContactBook *book, const char *name) {
    size_t idx = 0;
    if (!contact_book_find_exact(book, name, &idx)) {
        return 0;
    }
    for (size_t i = idx; i + 1 < book->count; i++) {
        book->items[i] = book->items[i + 1];
    }
    book->count--;
    return 1;
}

void contact_book_sort_by_name(ContactBook *book) {
    if (!book || book->count < 2) return;
    qsort(book->items, book->count, sizeof(Contact), compare_contacts_by_name);
}

int contact_book_save_file(const ContactBook *book, const char *path) {
    if (!book || !path) return 0;
    FILE *fp = fopen(path, "w");
    if (!fp) return 0;

    fprintf(fp, "# name|email|phone|birthday\n");
    for (size_t i = 0; i < book->count; i++) {
        const Contact *c = &book->items[i];
        fprintf(fp, "%s|%s|%s|%s\n", c->name, c->email, c->phone, c->birthday);
    }
    return fclose(fp) == 0 ? 1 : 0;
}

int contact_book_load_file(ContactBook *book, const char *path) {
    if (!book || !path) return 0;
    FILE *fp = fopen(path, "r");
    if (!fp) return 0;

    char line[512];
    while (fgets(line, (int)sizeof(line), fp) != NULL) {
        line[strcspn(line, "\r\n")] = '\0';
        if (line[0] == '\0' || line[0] == '#') {
            continue;
        }

        char *p1 = strchr(line, '|');
        if (!p1) continue;
        *p1 = '\0';

        char *p2 = strchr(p1 + 1, '|');
        if (!p2) continue;
        *p2 = '\0';

        char *p3 = strchr(p2 + 1, '|');
        if (!p3) continue;
        *p3 = '\0';

        Contact parsed;
        copy_sanitized(parsed.name, sizeof(parsed.name), line);
        copy_sanitized(parsed.email, sizeof(parsed.email), p1 + 1);
        copy_sanitized(parsed.phone, sizeof(parsed.phone), p2 + 1);
        copy_sanitized(parsed.birthday, sizeof(parsed.birthday), p3 + 1);

        if (!is_blank_str(parsed.name)) {
            if (!contact_book_add(book, &parsed)) {
                fclose(fp);
                return 0;
            }
        }
    }

    fclose(fp);
    return 1;
}
