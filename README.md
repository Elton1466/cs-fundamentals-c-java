<div align="center">

# Computer Science Fundamentals (ISO C99 & Java 17)

**Curated monorepo consolidating foundational Computer Science engineering projects in ISO C99 and Java 17 — featuring a Neander assembly compiler, sorting complexity benchmarks, linear ADTs, a JUnit-tested OOP Blackjack engine, and a JavaFX/SQLite desktop MVC + DAO application.**

[🇺🇸 English](#-english) · [🇧🇷 Português](#-português)

[![CI](https://img.shields.io/github/actions/workflow/status/Elton1466/cs-fundamentals-c-java/ci.yml?style=flat-square&label=CI)](https://github.com/Elton1466/cs-fundamentals-c-java/actions)
[![C99](https://img.shields.io/badge/ISO_C-99-A8B9CC?style=flat-square&logo=c&logoColor=black)](c-systems-and-algorithms/)
[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](java-blackjack-cli/)
[![JavaFX](https://img.shields.io/badge/JavaFX-17_%2B_SQLite-007396?style=flat-square)](java-task-manager-javafx/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](LICENSE)

</div>

---

## 🇺🇸 English

### Monorepo Modules

| Module | Stack | Highlights | Verification |
| :--- | :--- | :--- | :--- |
| [**`c-systems-and-algorithms/`**](c-systems-and-algorithms/) | `ISO C99` · `GCC` · `Make` | Neander machine-code assembler, 6 sorting algorithm benchmarks, dynamic Stack/Queue ADTs, file-backed contact manager | `gcc -Wall -Wextra -std=c99` |
| [**`java-blackjack-cli/`**](java-blackjack-cli/) | `Java 17` · `Maven` · `JUnit 5` | Multiplayer OOP Blackjack engine with ASCII card formatter, dynamic Ace valuation & dealer AI | `mvn test` (JUnit 5) |
| [**`java-task-manager-javafx/`**](java-task-manager-javafx/) | `Java 17` · `JavaFX 17` · `SQLite` | Desktop task manager implementing MVC + DAO layers with isolated SQLite persistence tests | `mvn test` (JUnit 5 + SQLite) |

### Structure & CI Matrix

```mermaid
flowchart LR
    Repo[cs-fundamentals-c-java] --> C[c-systems-and-algorithms · C99]
    Repo --> BJ[java-blackjack-cli · Java 17]
    Repo --> FX[java-task-manager-javafx · JavaFX + SQLite]
    C --> CI1[GitHub Actions · gcc -Wall -Wextra]
    BJ --> CI2[GitHub Actions · mvn test]
    FX --> CI3[GitHub Actions · mvn test DAO]
```

### Quick Start

```bash
git clone https://github.com/Elton1466/cs-fundamentals-c-java.git
cd cs-fundamentals-c-java

# 1. Build all C99 programs
cd c-systems-and-algorithms && make && cd ..

# 2. Run Blackjack JUnit 5 suite
cd java-blackjack-cli && mvn test && cd ..

# 3. Run JavaFX SQLite DAO tests (or launch GUI via `mvn javafx:run`)
cd java-task-manager-javafx && mvn test && cd ..
```

### AI Assistance Note

AI coding tools were used as a development assistant during monorepo consolidation, build hygiene cleanup, JUnit 5 DAO test scaffolding, CI matrix configuration, and bilingual documentation. All implementations and validations were reviewed and verified by the author.

### License & Contact

Licensed under the [MIT License](LICENSE).  
**Author:** Elton Lima Araujo · [LinkedIn](https://www.linkedin.com/in/elton-lima-araujo/) · [Email](mailto:eltonlimaaraujo@outlook.com) · [Portfolio](https://portfolio-elton-araujo.vercel.app/)

---

## 🇧🇷 Português

### Módulos do Monorepo

- **[`c-systems-and-algorithms/`](c-systems-and-algorithms/):** Montador da arquitetura Neander em ISO C99, comparativo empírico de 6 algoritmos de ordenação, TADs de Pilha/Fila com alocação dinâmica e agenda de contatos em arquivo.
- **[`java-blackjack-cli/`](java-blackjack-cli/):** Motor orientado a objetos de Blackjack (21) multiplayer em Java 17 com renderização ASCII no terminal e testes unitários JUnit 5.
- **[`java-task-manager-javafx/`](java-task-manager-javafx/):** Gerenciador de tarefas desktop em JavaFX 17 + SQLite estruturado em MVC + DAO, higienizado (sem `target/`, `.idea/` ou bancos locais commitados) e validado com testes JUnit 5.

### Execução Rápida

```bash
# Compilar projetos em C99
cd c-systems-and-algorithms && make

# Executar testes do Blackjack (Java 17)
cd java-blackjack-cli && mvn test

# Executar testes DAO SQLite ou abrir interface JavaFX
cd java-task-manager-javafx && mvn test
```

### Nota sobre Uso de IA

Ferramentas de IA foram utilizadas como apoio na consolidação do monorepo, higienização de artefatos de build, criação de testes DAO em JUnit 5, configuração do CI em matriz e documentação bilíngue. Todas as implementações e validações foram revisadas e verificadas pelo autor.

### Licença & Contato

Distribuído sob a licença [MIT](LICENSE).  
**Autor:** Elton Lima Araujo · [LinkedIn](https://www.linkedin.com/in/elton-lima-araujo/) · [E-mail](mailto:eltonlimaaraujo@outlook.com) · [Portfólio](https://portfolio-elton-araujo.vercel.app/)

---

<div align="center">

[↑ Back to Top / Voltar ao topo](#computer-science-fundamentals-iso-c99--java-17)

</div>
