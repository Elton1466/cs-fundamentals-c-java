#ifndef NEANDER_ASSEMBLER_H
#define NEANDER_ASSEMBLER_H

#include <stddef.h>
#include <stdint.h>

#define NEANDER_MEM_CELLS 256
#define NEANDER_HEADER_SIZE 4
#define NEANDER_MEM_FILE_SIZE (NEANDER_HEADER_SIZE + (NEANDER_MEM_CELLS * 2))

typedef enum {
    NEANDER_OK = 0,
    NEANDER_ERR_IO = 1,
    NEANDER_ERR_UNKNOWN_OPCODE = 2,
    NEANDER_ERR_MISSING_OPERAND = 3,
    NEANDER_ERR_INVALID_OPERAND = 4,
    NEANDER_ERR_MEMORY_OVERFLOW = 5
} NeanderStatus;

typedef struct {
    NeanderStatus status;
    size_t error_line;
    size_t words_written;
    char error_message[128];
} NeanderAssembleResult;

/**
 * Assemble a Neander assembly source file into a standard 516-byte .mem binary image.
 * Supports comments starting with ';' and hex operands in range 0x00..0xFF.
 */
NeanderAssembleResult neander_assemble_file(const char *input_path, const char *output_path);

/**
 * Parse a hexadecimal address string into an 8-bit Neander address (0x00..0xFF).
 * Returns 1 on success, 0 on invalid syntax or out-of-range value.
 */
int neander_parse_hex_byte(const char *token, uint8_t *out_value);

#endif /* NEANDER_ASSEMBLER_H */
