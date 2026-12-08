#include "neander_assembler.h"

#include <stdio.h>
#include <string.h>

static int read_line_trimmed(char *buf, size_t size) {
    if (!fgets(buf, (int)size, stdin)) {
        return 0;
    }
    buf[strcspn(buf, "\r\n")] = '\0';
    return 1;
}

int main(int argc, char *argv[]) {
    char input_buf[256];
    char output_buf[256];
    const char *input_path = NULL;
    const char *output_path = "prog1.mem";

    if (argc >= 2) {
        if (strcmp(argv[1], "-h") == 0 || strcmp(argv[1], "--help") == 0) {
            printf("Usage: %s <input.asm> [output.mem]\n", argv[0]);
            return 0;
        }
        input_path = argv[1];
        if (argc >= 3) {
            output_path = argv[2];
        }
    } else {
        printf("Source assembly file path (e.g., examples/sum.asm): ");
        if (!read_line_trimmed(input_buf, sizeof(input_buf)) || input_buf[0] == '\0') {
            fprintf(stderr, "Error: no input file provided.\n");
            return 1;
        }
        input_path = input_buf;

        printf("Output .mem file path [prog1.mem]: ");
        if (read_line_trimmed(output_buf, sizeof(output_buf)) && output_buf[0] != '\0') {
            output_path = output_buf;
        }
    }

    NeanderAssembleResult res = neander_assemble_file(input_path, output_path);
    if (res.status != NEANDER_OK) {
        fprintf(stderr, "Assembly error: %s\n", res.error_message);
        return 1;
    }

    printf("Assembled %zu bytes into '%s' (%d-byte Neander .mem image).\n",
           res.words_written, output_path, NEANDER_MEM_FILE_SIZE);
    return 0;
}
