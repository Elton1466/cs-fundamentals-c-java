package dev.elton.blackjack.model;

import java.util.Objects;

/**
 * Immutable value object representing a single playing card.
 */
public final class Card {
    private final Suit suit;
    private final Rank rank;

    public Card(Suit suit, Rank rank) {
        this.suit = Objects.requireNonNull(suit, "Suit must not be null.");
        this.rank = Objects.requireNonNull(rank, "Rank must not be null.");
    }

    public Suit getSuit() {
        return suit;
    }

    public Rank getRank() {
        return rank;
    }

    public int getBasePoints() {
        return rank.getBaseValue();
    }

    public boolean isAce() {
        return rank.isAce();
    }

    @Override
    public String toString() {
        return "[" + rank.getLabel() + suit.getSymbol() + "]";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Card card)) {
            return false;
        }
        return suit == card.suit && rank == card.rank;
    }

    @Override
    public int hashCode() {
        return Objects.hash(suit, rank);
    }
}
