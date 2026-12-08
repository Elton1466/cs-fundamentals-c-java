CC ?= gcc
CFLAGS ?= -std=c99 -Wall -Wextra -Werror -Wpedantic -Wshadow -Wstrict-prototypes -O2 -Iinclude
SAN_FLAGS ?= -std=c99 -Wall -Wextra -Werror -Wpedantic -Wshadow -Wstrict-prototypes -g -O1 -fsanitize=address,undefined -Iinclude
BUILD_DIR := build
TEST_DIR := $(BUILD_DIR)/tests

TARGETS := \
	$(BUILD_DIR)/neander_assembler \
	$(BUILD_DIR)/sorting_benchmarks \
	$(BUILD_DIR)/stack_queue_adt \
	$(BUILD_DIR)/contact_manager

TEST_BINS := \
	$(TEST_DIR)/test_neander_assembler \
	$(TEST_DIR)/test_sorting_algorithms \
	$(TEST_DIR)/test_stack_queue_adt \
	$(TEST_DIR)/test_contact_manager

.PHONY: all test benchmark clean

all: $(TARGETS)

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

$(TEST_DIR):
	mkdir -p $(TEST_DIR)

$(BUILD_DIR)/neander_assembler: src/neander_assembler.c src/neander_assembler_cli.c include/neander_assembler.h | $(BUILD_DIR)
	$(CC) $(CFLAGS) -o $@ src/neander_assembler.c src/neander_assembler_cli.c

$(BUILD_DIR)/sorting_benchmarks: src/sorting_algorithms.c src/sorting_benchmarks_cli.c include/sorting_algorithms.h | $(BUILD_DIR)
	$(CC) $(CFLAGS) -o $@ src/sorting_algorithms.c src/sorting_benchmarks_cli.c

$(BUILD_DIR)/stack_queue_adt: src/stack_queue_adt.c src/stack_queue_cli.c include/stack_queue_adt.h | $(BUILD_DIR)
	$(CC) $(CFLAGS) -o $@ src/stack_queue_adt.c src/stack_queue_cli.c

$(BUILD_DIR)/contact_manager: src/contact_manager.c src/contact_manager_cli.c include/contact_manager.h | $(BUILD_DIR)
	$(CC) $(CFLAGS) -o $@ src/contact_manager.c src/contact_manager_cli.c

$(TEST_DIR)/test_neander_assembler: src/neander_assembler.c tests/test_neander_assembler.c include/neander_assembler.h | $(TEST_DIR)
	$(CC) $(SAN_FLAGS) -o $@ src/neander_assembler.c tests/test_neander_assembler.c

$(TEST_DIR)/test_sorting_algorithms: src/sorting_algorithms.c tests/test_sorting_algorithms.c include/sorting_algorithms.h | $(TEST_DIR)
	$(CC) $(SAN_FLAGS) -o $@ src/sorting_algorithms.c tests/test_sorting_algorithms.c

$(TEST_DIR)/test_stack_queue_adt: src/stack_queue_adt.c tests/test_stack_queue_adt.c include/stack_queue_adt.h | $(TEST_DIR)
	$(CC) $(SAN_FLAGS) -o $@ src/stack_queue_adt.c tests/test_stack_queue_adt.c

$(TEST_DIR)/test_contact_manager: src/contact_manager.c tests/test_contact_manager.c include/contact_manager.h | $(TEST_DIR)
	$(CC) $(SAN_FLAGS) -o $@ src/contact_manager.c tests/test_contact_manager.c

test: $(TEST_BINS)
	@for bin in $(TEST_BINS); do ./$$bin || exit 1; done

benchmark: $(BUILD_DIR)/sorting_benchmarks
	./$(BUILD_DIR)/sorting_benchmarks --benchmark 1000

clean:
	rm -rf $(BUILD_DIR) *.o *.mem contacts.txt ListaDeContatos.txt
