CC ?= gcc
CFLAGS ?= -Wall -Wextra -std=c99 -O2
BUILD_DIR := build

TARGETS := \
	$(BUILD_DIR)/neander_assembler \
	$(BUILD_DIR)/sorting_benchmarks \
	$(BUILD_DIR)/stack_queue_adt \
	$(BUILD_DIR)/contact_manager

.PHONY: all clean

all: $(TARGETS)

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

$(BUILD_DIR)/neander_assembler: src/neander_assembler.c | $(BUILD_DIR)
	$(CC) $(CFLAGS) -o $@ $<

$(BUILD_DIR)/sorting_benchmarks: src/sorting_benchmarks.c | $(BUILD_DIR)
	$(CC) $(CFLAGS) -o $@ $< -lm

$(BUILD_DIR)/stack_queue_adt: src/stack_queue_adt.c | $(BUILD_DIR)
	$(CC) $(CFLAGS) -o $@ $<

$(BUILD_DIR)/contact_manager: src/contact_manager.c | $(BUILD_DIR)
	$(CC) $(CFLAGS) -o $@ $<

clean:
	rm -rf $(BUILD_DIR) *.o *.mem ListaDeContatos.txt
