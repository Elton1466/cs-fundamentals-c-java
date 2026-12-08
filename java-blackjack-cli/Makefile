# ==============================================================================
# Makefile - java-blackjack-cli (Java 17 OOP Blackjack Engine)
# ==============================================================================

MVN ?= mvn

.PHONY: all build test run clean

all: build

build:
	$(MVN) clean package -DskipTests=false

test:
	$(MVN) test

run: build
	java -jar target/java-blackjack-cli-2.0.0.jar

clean:
	$(MVN) clean
