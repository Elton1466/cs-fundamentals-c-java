package dev.elton.blackjack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Standard 52-card deck supporting injectable Random or scripted card sequences for testing.
 */
public class Deck {
    private final List<Card> cards;
    private final Random random;
    private final boolean autoReset;

    public Deck() {
        this(new Random());
    }

    public Deck(Random random) {
        this.cards = new ArrayList<>(52);
        this.random = Objects.requireNonNull(random, "Random must not be null.");
        this.autoReset = true;
        reset();
    }

    /**
     * Create a deterministic deck that draws cards in the exact order given (index 0 drawn first).
     */
    public static Deck scripted(List<Card> orderedCards) {
        Objects.requireNonNull(orderedCards, "Ordered cards must not be null.");
        List<Card> reversed = new ArrayList<>(orderedCards);
        Collections.reverse(reversed);
        return new Deck(reversed, false);
    }

    private Deck(List<Card> initialStack, boolean autoReset) {
        this.cards = initialStack;
        this.random = new Random();
        this.autoReset = autoReset;
    }

    public final void reset() {
        cards.clear();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }
        shuffle();
    }

    public void shuffle() {
        Collections.shuffle(cards, random);
    }

    public Card draw() {
        if (cards.isEmpty()) {
            if (!autoReset) {
                throw new IllegalStateException("Scripted deck has no remaining cards.");
            }
            reset();
        }
        return cards.remove(cards.size() - 1);
    }

    public int getRemainingCount() {
        return cards.size();
    }
}
