package dev.elton.blackjack.model;

/**
 * House dealer required to hit until reaching a score of at least 17.
 */
public class Dealer extends Player {
    private static final int DEALER_STAND_THRESHOLD = 17;

    public Dealer() {
        super("Dealer");
    }

    public boolean shouldHit() {
        return getScore() < DEALER_STAND_THRESHOLD;
    }
}
