package dev.elton.blackjack.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DeckAndPlayerTest {

    @Test
    @DisplayName("Standard deck contains 52 unique cards and auto-resets when exhausted")
    void standardDeckHas52UniqueCardsAndAutoResets() {
        Deck deck = new Deck(new Random(42L));
        assertEquals(52, deck.getRemainingCount());

        Set<Card> seen = new HashSet<>();
        for (int i = 0; i < 52; i++) {
            seen.add(deck.draw());
        }
        assertEquals(52, seen.size());
        assertEquals(0, deck.getRemainingCount());

        // Drawing the 53rd card triggers automatic reset + shuffle
        Card next = deck.draw();
        assertNotNull(next);
        assertEquals(51, deck.getRemainingCount());
    }

    @Test
    @DisplayName("HumanPlayer manages exact BigDecimal bets, 3:2 payouts, refunds, and losses")
    void humanPlayerBigDecimalBetLifecycle() {
        HumanPlayer player = new HumanPlayer("Alice", new BigDecimal("100.00"));
        assertTrue(player.hasChips());

        assertFalse(player.placeBet(BigDecimal.ZERO));
        assertFalse(player.placeBet(new BigDecimal("-5.00")));
        assertFalse(player.placeBet(new BigDecimal("100.01")));

        assertTrue(player.placeBet(new BigDecimal("15.50")));
        assertEquals(new BigDecimal("84.50"), player.getChipBalance());
        assertEquals(new BigDecimal("15.50"), player.getCurrentBet());

        // 3:2 Natural Blackjack payout (2.5x): 15.50 * 2.5 = 38.75 -> 84.50 + 38.75 = 123.25
        player.payout(new BigDecimal("2.5"));
        assertEquals(new BigDecimal("123.25"), player.getChipBalance());
        assertEquals(new BigDecimal("0.00"), player.getCurrentBet());

        assertTrue(player.placeBet(new BigDecimal("23.25")));
        player.refundBet();
        assertEquals(new BigDecimal("123.25"), player.getChipBalance());

        assertTrue(player.placeBet(new BigDecimal("23.25")));
        player.loseBet();
        assertEquals(new BigDecimal("100.00"), player.getChipBalance());
    }

    @Test
    @DisplayName("Dealer hits below 17 and stands at 17 or above")
    void dealerHitsUnderSeventeen() {
        Dealer dealer = new Dealer();
        dealer.receiveCard(new Card(Suit.SPADES, Rank.TEN));
        dealer.receiveCard(new Card(Suit.HEARTS, Rank.SIX));
        assertTrue(dealer.shouldHit());

        dealer.receiveCard(new Card(Suit.CLUBS, Rank.ACE)); // 10 + 6 + 1 = 17
        assertFalse(dealer.shouldHit());
    }
}
