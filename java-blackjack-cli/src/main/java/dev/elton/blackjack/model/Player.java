package dev.elton.blackjack.model;

import java.util.Objects;

/**
 * Abstract base participant in a Blackjack table (HumanPlayer and Dealer).
 */
public abstract class Player {
    private final String name;
    private final Hand hand;

    protected Player(String name) {
        String normalized = Objects.requireNonNull(name, "Player name must not be null.").trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Player name must not be blank.");
        }
        this.name = normalized;
        this.hand = new Hand();
    }

    public String getName() {
        return name;
    }

    public Hand getHand() {
        return hand;
    }

    public void receiveCard(Card card) {
        hand.addCard(card);
    }

    public void clearHand() {
        hand.clear();
    }

    public int getScore() {
        return hand.calculateScore();
    }

    public boolean isBust() {
        return hand.isBust();
    }

    public boolean isBlackjack() {
        return hand.isBlackjack();
    }
}
