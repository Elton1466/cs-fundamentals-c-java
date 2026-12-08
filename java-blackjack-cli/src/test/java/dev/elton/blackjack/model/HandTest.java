package dev.elton.blackjack.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HandTest {

    private Hand hand;

    @BeforeEach
    void setUp() {
        hand = new Hand();
    }

    @Test
    @DisplayName("Calculates standard score without Aces")
    void calculatesScoreWithoutAce() {
        hand.addCard(new Card(Suit.DIAMONDS, Rank.TEN));
        hand.addCard(new Card(Suit.SPADES, Rank.SEVEN));
        assertEquals(17, hand.calculateScore());
        assertFalse(hand.isBust());
        assertFalse(hand.isBlackjack());
    }

    @Test
    @DisplayName("Values Ace as 11 when hand does not exceed 21")
    void valuesAceAsEleven() {
        hand.addCard(new Card(Suit.HEARTS, Rank.ACE));
        hand.addCard(new Card(Suit.CLUBS, Rank.NINE));
        assertEquals(20, hand.calculateScore());
    }

    @Test
    @DisplayName("Downgrades Ace from 11 to 1 to avoid busting")
    void downgradesAceToOneOnOverflow() {
        hand.addCard(new Card(Suit.HEARTS, Rank.ACE));
        hand.addCard(new Card(Suit.CLUBS, Rank.KING));
        hand.addCard(new Card(Suit.DIAMONDS, Rank.FIVE));
        assertEquals(16, hand.calculateScore());
        assertFalse(hand.isBust());
    }

    @Test
    @DisplayName("Handles multiple Aces dynamically")
    void handlesMultipleAces() {
        hand.addCard(new Card(Suit.HEARTS, Rank.ACE));
        hand.addCard(new Card(Suit.SPADES, Rank.ACE));
        assertEquals(12, hand.calculateScore());

        hand.addCard(new Card(Suit.CLUBS, Rank.NINE));
        assertEquals(21, hand.calculateScore());
        assertFalse(hand.isBlackjack()); // 3 cards == 21 is NOT Natural Blackjack
    }

    @Test
    @DisplayName("Identifies Natural Blackjack (21 with 2 cards)")
    void identifiesNaturalBlackjack() {
        hand.addCard(new Card(Suit.SPADES, Rank.ACE));
        hand.addCard(new Card(Suit.HEARTS, Rank.JACK));
        assertTrue(hand.isBlackjack());
        assertEquals(21, hand.calculateScore());
    }

    @Test
    @DisplayName("Detects bust when score exceeds 21")
    void detectsBust() {
        hand.addCard(new Card(Suit.SPADES, Rank.TEN));
        hand.addCard(new Card(Suit.HEARTS, Rank.KING));
        hand.addCard(new Card(Suit.DIAMONDS, Rank.FIVE));
        assertTrue(hand.isBust());
        assertEquals(25, hand.calculateScore());
    }
}
