#include "neander_assembler.h"

#include <ctype.h>
#include <errno.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

typedef struct {
    const char *mnemonic;
    uint8_t opcode;
    int has_operand;
} NeanderOpcodeEntry;

static const NeanderOpcodeEntry OPCODE_TABLE[] = {
    {"NOP", 0x00u, 0},
    {"STA", 0x10u, 1},
    {"LDA", 0x20u, 1},
    {"ADD", 0x30u, 1},
    {"OR",  0x40u, 1},
    {"AND", 0x50u, 1},
    {"NOT", 0x60u, 0},
    {"JMP", 0x80u, 1},
    {"JN",  0x90u, 1},
    {"JZ",  0xA0u, 1},
    {"HLT", 0xF0u, 0}
};

static const uint8_t NEANDER_MAGIC_HEADER[NEANDER_HEADER_SIZE] = {0x03u, 0x4Eu, 0x44u, 0x52u};

static void to_upper_ascii(char *str) {
    for (size_t i = 0; str[i] != '\0'; i++) {
        str[i] = (char)toupper((unsigned char)str[i]);
    }
}

static const NeanderOpcodeEntry *lookup_opcode(const char *mnemonic) {
    size_t count = sizeof(OPCODE_TABLE) / sizeof(OPCODE_TABLE[0]);
    for (size_t i = 0; i < count; i++) {
        if (strcmp(OPCODE_TABLE[i].mnemonic, mnemonic) == 0) {
            return &OPCODE_TABLE[i];
        }
    }
    return NULL;
}

int neander_parse_hex_byte(const char *token, uint8_t *out_value) {
    if (!token || !out_value || token[0] == '\0') {
        return 0;
    }
    if (token[0] == '+' || token[0] == '-') {
        return 0;
    }

    const char *hex_part = token;
    if (token[0] == '0' && (token[1] == 'x' || token[1] == 'X')) {
        hex_part = token + 2;
    }
    if (hex_part[0] == '\0') {
        return 0;
    }
    for (size_t i = 0; hex_part[i] != '\0'; i++) {
        if (!isxdigit((unsigned char)hex_part[i])) {
            return 0;
        }
    }

    errno = 0;
    char *endptr = NULL;
    unsigned long parsed = strtoul(hex_part, &endptr, 16);
    if (errno != 0 || endptr == hex_part || *endptr != '\0' || parsed > 0xFFul) {
        return 0;
    }

    *out_value = (uint8_t)parsed;
    return 1;
}

static void strip_comment(char *line) {
    char *comment = strchr(line, ';');
    if (comment != NULL) {
        *comment = '\0';
    }
}

NeanderAssembleResult neander_assemble_file(const char *input_path, const char *output_path) {
    NeanderAssembleResult result;
    memset(&result, 0, sizeof(result));
    result.status = NEANDER_OK;

    if (!input_path || !output_path) {
        result.status = NEANDER_ERR_IO;
        snprintf(result.error_message, sizeof(result.error_message), "Input and output paths are required.");
        return result;
    }

    FILE *src = fopen(input_path, "r");
    if (!src) {
        result.status = NEANDER_ERR_IO;
        snprintf(result.error_message, sizeof(result.error_message), "Could not open source file: %s", input_path);
        return result;
    }

    uint8_t memory[NEANDER_MEM_CELLS];
    memset(memory, 0, sizeof(memory));
    size_t addr = 0;
    size_t line_num = 0;
    char line_buf[256];

    while (fgets(line_buf, (int)sizeof(line_buf), src) != NULL) {
        line_num++;
        strip_comment(line_buf);

        char mnemonic[32];
        char operand_tok[32];
        char extra_tok[32];
        int tokens = sscanf(line_buf, "%31s %31s %31s", mnemonic, operand_tok, extra_tok);
        if (tokens <= 0) {
            continue;
        }

        to_upper_ascii(mnemonic);
        const NeanderOpcodeEntry *entry = lookup_opcode(mnemonic);
        if (!entry) {
            result.status = NEANDER_ERR_UNKNOWN_OPCODE;
            result.error_line = line_num;
            snprintf(result.error_message, sizeof(result.error_message),
                     "Line %zu: unknown mnemonic '%s'.", line_num, mnemonic);
            fclose(src);
            return result;
        }

        size_t needed = entry->has_operand ? 2u : 1u;
        if (addr + needed > NEANDER_MEM_CELLS) {
            result.status = NEANDER_ERR_MEMORY_OVERFLOW;
            result.error_line = line_num;
            snprintf(result.error_message, sizeof(result.error_message),
                     "Line %zu: program exceeds 256-byte Neander memory limit.", line_num);
            fclose(src);
            return result;
        }

        memory[addr++] = entry->opcode;

        if (entry->has_operand) {
            if (tokens < 2) {
                result.status = NEANDER_ERR_MISSING_OPERAND;
                result.error_line = line_num;
                snprintf(result.error_message, sizeof(result.error_message),
                         "Line %zu: instruction '%s' requires a hex operand (00..FF).", line_num, mnemonic);
                fclose(src);
                return result;
            }
            uint8_t operand_val = 0;
            if (!neander_parse_hex_byte(operand_tok, &operand_val)) {
                result.status = NEANDER_ERR_INVALID_OPERAND;
                result.error_line = line_num;
                snprintf(result.error_message, sizeof(result.error_message),
                         "Line %zu: invalid hex operand '%s' (expected 00..FF).", line_num, operand_tok);
                fclose(src);
                return result;
            }
            memory[addr++] = operand_val;
        }
    }
    fclose(src);

    FILE *dst = fopen(output_path, "wb");
    if (!dst) {
        result.status = NEANDER_ERR_IO;
        snprintf(result.error_message, sizeof(result.error_message), "Could not create output file: %s", output_path);
        return result;
    }

    uint8_t image[NEANDER_MEM_FILE_SIZE];
    memcpy(image, NEANDER_MAGIC_HEADER, NEANDER_HEADER_SIZE);
    for (size_t i = 0; i < NEANDER_MEM_CELLS; i++) {
        /* Explicit little-endian 16-bit cell encoding independent of host endianness. */
        image[NEANDER_HEADER_SIZE + (i * 2)] = memory[i];
        image[NEANDER_HEADER_SIZE + (i * 2) + 1] = 0x00u;
    }

    size_t written = fwrite(image, 1, sizeof(image), dst);
    if (fclose(dst) != 0 || written != sizeof(image)) {
        result.status = NEANDER_ERR_IO;
        snprintf(result.error_message, sizeof(result.error_message), "Failed writing complete .mem image.");
        return result;
    }

    result.words_written = addr;
    return result;
}
