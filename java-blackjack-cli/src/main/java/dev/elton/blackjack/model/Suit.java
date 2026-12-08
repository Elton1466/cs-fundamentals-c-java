package dev.elton.blackjack.model;

/**
 * Standard four playing-card suits.
 */
public enum Suit {
    SPADES("♠", "Black"),
    HEARTS("♥", "Red"),
    DIAMONDS("♦", "Red"),
    CLUBS("♣", "Black");

    private final String symbol;
    private final String color;

    Suit(String symbol, String color) {
        this.symbol = symbol;
        this.color = color;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getColor() {
        return color;
    }

    @Override
    public String toString() {
        return symbol;
    }
}
