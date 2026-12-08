# Java 17 Blackjack CLI (OOP, BigDecimal & JUnit 5)

Object-oriented multiplayer Blackjack (21) engine in Java 17 (`dev.elton.blackjack`) featuring immutable `Card` value objects, injectable `Deck` (supporting scripted deterministic testing), exact `BigDecimal` chip balances/payouts (3:2 Natural Blackjack), dynamic Ace valuation (`1` vs `11`), ASCII card rendering, and JUnit 5 + JaCoCo test suites (`HandTest`, `DeckAndPlayerTest`, `BlackjackGameServiceTest`, `CardAsciiFormatterTest`).

```bash
# Run unit tests & generate JaCoCo coverage report
mvn test

# Package and play
mvn package
java -jar target/java-blackjack-cli-2.0.0.jar
```
