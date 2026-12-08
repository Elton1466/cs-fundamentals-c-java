# ==============================================================================
# Makefile - lista-tarefas-javafx
# Automação de compilação, execução e limpeza
# ==============================================================================

MVN = mvn

all: build

build:
	$(MVN) clean compile

run:
	$(MVN) javafx:run

clean:
	$(MVN) clean
	rm -f *.db

.PHONY: all build run clean
