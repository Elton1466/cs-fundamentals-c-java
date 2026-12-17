<div align="center">

# Fundamentos de Ciência da Computação (ISO C99 & Java 17)

**Monorepo curado de projetos fundamentais de Ciência da Computação em ISO C99 e Java 17 — incluindo bibliotecas C99 modulares testadas com ASan/UBSan, benchmark empírico de 7 algoritmos de ordenação, motor OOP de Blackjack com `BigDecimal` e gerenciador de tarefas JavaFX 17 + SQLite em MVC + Repository.**

[![CI](https://img.shields.io/github/actions/workflow/status/Elton1466/cs-fundamentals-c-java/ci.yml?style=flat-square&label=CI)](https://github.com/Elton1466/cs-fundamentals-c-java/actions)
[![ISO C99](https://img.shields.io/badge/ISO_C-99_%2B_ASan%2FUBSan-A8B9CC?style=flat-square&logo=c&logoColor=black)](c-systems-and-algorithms/)
[![Java 17](https://img.shields.io/badge/Java-17_%2B_JUnit_5-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](java-blackjack-cli/)
[![JavaFX](https://img.shields.io/badge/JavaFX-17_%2B_SQLite-007396?style=flat-square)](java-task-manager-javafx/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](LICENSE)

> [🇺🇸 Read the English documentation](README.md)

</div>

---

## 1. Visão Geral

O `cs-fundamentals-c-java` consolida três projetos fundamentais de engenharia de software em dois ecossistemas compilados — **ISO C99** e **Java 17** — sob um pipeline unificado de build, testes e integração contínua. Cada módulo desacopla a lógica principal da interface de entrada/saída, permitindo testar algoritmos, memória, regras de negócio e persistência SQLite de forma automatizada.

## 2. Módulos do Monorepo

- **[`c-systems-and-algorithms/`](c-systems-and-algorithms/) (ISO C99):**
  - **Montador Neander (`neander_assembler`):** Montador de passagem única orientado a tabela que traduz mnemônicos e endereços hexadecimais (`00`–`FF`) em imagens `.mem` padrão de 516 bytes independentes de endianness, com validação sintática por linha.
  - **Benchmark de Ordenação (`sorting_benchmarks`):** 7 algoritmos (Bubble, Selection, Insertion, Radix base-256 seguro para inteiros negativos, Merge, Quick com mediana de três e Heap Sort) com modo CLI `--benchmark [N]` medindo comparações, escritas/trocas e tempo real.
  - **TADs Dinâmicos (`stack_queue_adt`):** Pilha (LIFO) e Fila (FIFO) com alocação dinâmica em lista encadeada ($O(1)$) e liberação completa verificada pelo AddressSanitizer.
  - **Agenda de Contatos (`contact_manager`):** Estrutura dinâmica com CRUD, busca exata/parcial case-insensitive, ordenação alfabética com `qsort` e persistência bidirecional (`load` + `save`).
- **[`java-blackjack-cli/`](java-blackjack-cli/) (Java 17 + Maven + JUnit 5):**
  - Motor OOP de Blackjack multiplayer (`dev.elton.blackjack`) com `Card` imutável, `Deck` injetável para testes determinísticos, saldo e apostas exatos em `BigDecimal`, pagamento 3:2 para Blackjack Natural, ajuste dinâmico de Ás (`1` ou `11`), suporte a jogador fora da rodada (aposta zero) e renderização ASCII.
- **[`java-task-manager-javafx/`](java-task-manager-javafx/) (Java 17 + JavaFX 17 + SQLite + JUnit 5):**
  - Aplicação desktop (`dev.elton.taskmanager`) em MVC + injeção de dependência (`TaskRepository` → `SqliteTaskDAO`), queries parametrizadas com `PreparedStatement` e `enum TaskFilter`, recuperação de chaves geradas (`RETURN_GENERATED_KEYS`), validação de linhas afetadas e testes JUnit 5 isolados com `@TempDir`.

### Capturas Visuais dos Módulos

#### ISO C99 — Benchmark de Ordenação, Montador Neander & Testes ASan/UBSan
<p align="center">
  <img src="docs/images/c99-benchmark-and-neander.svg" alt="Benchmark C99 de 7 Algoritmos, Montador Neander e Testes ASan/UBSan" width="920" />
</p>

#### JavaFX 17 + SQLite — Gerenciador de Tarefas Desktop (MVC + Repository)
<p align="center">
  <img src="docs/images/javafx-task-manager.png" alt="Interface Desktop do Gerenciador de Tarefas em JavaFX 17 e SQLite" width="720" />
</p>

<details>
<summary>Ver captura do Blackjack Multiplayer CLI (Java 17, cartas ASCII e saldo BigDecimal)</summary>

<p align="center">
  <img src="docs/images/java-blackjack-cli.svg" alt="Mesa e Resultados do Blackjack Multiplayer em Java 17 CLI" width="840" />
</p>

</details>

## 3. Instalação e Execução

### Pré-requisitos
- `gcc` e `make` (para o módulo ISO C99)
- JDK `17` e Maven `3.8+` (para os módulos Java 17)

```bash
git clone https://github.com/Elton1466/cs-fundamentals-c-java.git
cd cs-fundamentals-c-java

# Compilar todos os módulos
make build

# Executar todos os testes C99 (ASan/UBSan) e Java 17 (JUnit 5 + JaCoCo)
make test

# Executar benchmark empírico de ordenação em C99 (N = 1000)
make benchmark

# Montar programa exemplo Neander (gera imagem binária de 516 bytes)
./c-systems-and-algorithms/build/neander_assembler \
  c-systems-and-algorithms/examples/sum.asm prog1.mem

# Jogar Blackjack CLI (Java 17)
make -C java-blackjack-cli run

# Abrir Gerenciador de Tarefas JavaFX + SQLite
make -C java-task-manager-javafx run
```

## 4. Limitações Conhecidas

- **Montador Neander:** Passagem única com endereços hexadecimais numéricos (`00`–`FF`); suporte a labels simbólicos e `.DATA` está planejado no roadmap.
- **Testes da interface JavaFX:** Os testes automatizados JUnit 5 cobrem o modelo `Task` e a persistência `SqliteTaskDAO`; a renderização visual da janela JavaFX é validada manualmente.
- **Persistência da agenda em C:** Arquivo texto delimitado por `|` voltado a fundamentos de I/O em C, sem bloqueio concorrente multi-processo.

## 5. Autor & Transparência

**Elton Lima Araujo** — Graduando em Sistemas de Informação.  
[LinkedIn](https://www.linkedin.com/in/elton-lima-araujo/) · [Portfólio](https://portfolio-elton-araujo.vercel.app/) · [E-mail](mailto:eltonlimaaraujo@outlook.com)

*Nota sobre uso de IA: Ferramentas de IA foram utilizadas como apoio na refatoração arquitetural, expansão dos testes em C99/Java, configuração de CI/JaCoCo e documentação. Todas as decisões de engenharia, revisões de código e validações foram conduzidas e verificadas pelo autor.*

Distribuído sob a licença [MIT](LICENSE).
