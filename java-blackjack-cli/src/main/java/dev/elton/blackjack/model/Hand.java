package dev.elton.blackjack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Card hand with dynamic Ace valuation (11 reduced to 1 as needed to avoid busting).
 */
public class Hand {
    private static final int BLACKJACK_SCORE = 21;

    private final List<Card> cards = new ArrayList<>();

    public void addCard(Card card) {
        cards.add(Objects.requireNonNull(card, "Card must not be null."));
    }

    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public void clear() {
        cards.clear();
    }

    public int calculateScore() {
        int score = 0;
        int acesAsEleven = 0;

        for (Card card : cards) {
            score += card.getBasePoints();
            if (card.isAce()) {
                acesAsEleven++;
            }
        }

        while (score > BLACKJACK_SCORE && acesAsEleven > 0) {
            score -= 10;
            acesAsEleven--;
        }

        return score;
    }

    public boolean isBust() {
        return calculateScore() > BLACKJACK_SCORE;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && calculateScore() == BLACKJACK_SCORE;
    }

    public int size() {
        return cards.size();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Card card : cards) {
            sb.append(card).append(' ');
        }
        sb.append("(Total: ").append(calculateScore()).append(')');
        return sb.toString();
    }
}
