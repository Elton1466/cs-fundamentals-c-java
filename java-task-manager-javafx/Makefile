# ==============================================================================
# Makefile - java-task-manager-javafx (JavaFX 17 + SQLite MVC + Repository)
# ==============================================================================

MVN ?= mvn

.PHONY: all build test run clean

all: build

build:
	$(MVN) clean compile

test:
	$(MVN) test

run:
	$(MVN) javafx:run

clean:
	$(MVN) clean
	rm -f *.db
