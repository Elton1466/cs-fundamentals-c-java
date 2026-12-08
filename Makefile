# ==============================================================================
# Root Makefile - cs-fundamentals-c-java
# Unified build, test, benchmark, and cleanup across C99 and Java 17 modules
# ==============================================================================

.PHONY: all build test test-c test-java benchmark clean

all: build

build:
	$(MAKE) -C c-systems-and-algorithms all
	$(MAKE) -C java-blackjack-cli build
	$(MAKE) -C java-task-manager-javafx build

test-c:
	$(MAKE) -C c-systems-and-algorithms test

test-java:
	$(MAKE) -C java-blackjack-cli test
	$(MAKE) -C java-task-manager-javafx test

test: test-c test-java

benchmark:
	$(MAKE) -C c-systems-and-algorithms benchmark

clean:
	$(MAKE) -C c-systems-and-algorithms clean
	$(MAKE) -C java-blackjack-cli clean
	$(MAKE) -C java-task-manager-javafx clean
