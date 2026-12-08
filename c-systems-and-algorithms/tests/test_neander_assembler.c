#include "neander_assembler.h"

#include <assert.h>
#include <stdio.h>
#include <string.h>

static void write_temp_file(const char *path, const char *content) {
    FILE *fp = fopen(path, "w");
    assert(fp != NULL);
    fputs(content, fp);
    fclose(fp);
}

static void test_hex_byte_parser(void) {
    uint8_t val = 0;
    assert(neander_parse_hex_byte("00", &val) == 1 && val == 0x00u);
    assert(neander_parse_hex_byte("80", &val) == 1 && val == 0x80u);
    assert(neander_parse_hex_byte("0xFF", &val) == 1 && val == 0xFFu);
    assert(neander_parse_hex_byte("100", &val) == 0);
    assert(neander_parse_hex_byte("-10", &val) == 0);
    assert(neander_parse_hex_byte("ZZ", &val) == 0);
    assert(neander_parse_hex_byte("", &val) == 0);
}

static void test_valid_program_generates_516_byte_image(void) {
    const char *src = "/tmp/test_neander_valid.asm";
    const char *dst = "/tmp/test_neander_valid.mem";
    write_temp_file(src, "; Test program\nLDA 80\nNOT\nADD 81\nSTA 83\nHLT\n");

    NeanderAssembleResult res = neander_assemble_file(src, dst);
    assert(res.status == NEANDER_OK);
    assert(res.words_written == 8);

    FILE *fp = fopen(dst, "rb");
    assert(fp != NULL);
    uint8_t image[NEANDER_MEM_FILE_SIZE];
    size_t n = fread(image, 1, sizeof(image), fp);
    fclose(fp);
    assert(n == NEANDER_MEM_FILE_SIZE);

    /* Header: 0x03 'N' 'D' 'R' */
    assert(image[0] == 0x03u && image[1] == 0x4Eu && image[2] == 0x44u && image[3] == 0x52u);
    /* LDA 80 -> 0x20, 0x00, 0x80, 0x00 */
    assert(image[4] == 0x20u && image[5] == 0x00u);
    assert(image[6] == 0x80u && image[7] == 0x00u);
    /* NOT -> 0x60, 0x00 */
    assert(image[8] == 0x60u && image[9] == 0x00u);
    /* HLT at word index 7 -> byte offset 4 + 14 = 18 */
    assert(image[18] == 0xF0u && image[19] == 0x00u);

    remove(src);
    remove(dst);
}

static void test_rejects_invalid_opcode_and_missing_operand(void) {
    const char *src = "/tmp/test_neander_bad.asm";
    const char *dst = "/tmp/test_neander_bad.mem";

    write_temp_file(src, "LDA 80\nBADOP 10\nHLT\n");
    NeanderAssembleResult r1 = neander_assemble_file(src, dst);
    assert(r1.status == NEANDER_ERR_UNKNOWN_OPCODE);
    assert(r1.error_line == 2);

    write_temp_file(src, "STA\nHLT\n");
    NeanderAssembleResult r2 = neander_assemble_file(src, dst);
    assert(r2.status == NEANDER_ERR_MISSING_OPERAND);
    assert(r2.error_line == 1);

    write_temp_file(src, "ADD ZZ\nHLT\n");
    NeanderAssembleResult r3 = neander_assemble_file(src, dst);
    assert(r3.status == NEANDER_ERR_INVALID_OPERAND);
    assert(r3.error_line == 1);

    remove(src);
    remove(dst);
}

int main(void) {
    test_hex_byte_parser();
    test_valid_program_generates_516_byte_image();
    test_rejects_invalid_opcode_and_missing_operand();
    printf("[PASS] test_neander_assembler\n");
    return 0;
}
