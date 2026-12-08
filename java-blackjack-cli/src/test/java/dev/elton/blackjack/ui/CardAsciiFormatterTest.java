package dev.elton.blackjack.ui;

import dev.elton.blackjack.model.Card;
import dev.elton.blackjack.model.Rank;
import dev.elton.blackjack.model.Suit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CardAsciiFormatterTest {

    @Test
    @DisplayName("Renders visible ASCII card frames side by side")
    void formatsVisibleHand() {
        List<Card> cards = List.of(
                new Card(Suit.SPADES, Rank.ACE),
                new Card(Suit.DIAMONDS, Rank.TEN)
        );

        String ascii = CardAsciiFormatter.formatHand(cards, false);
        assertNotNull(ascii);
        assertTrue(ascii.contains("┌───────┐"));
        assertTrue(ascii.contains("│ A     │"));
        assertTrue(ascii.contains("│   ♠   │"));
        assertTrue(ascii.contains("│ 10    │"));
        assertTrue(ascii.contains("│   ♦   │"));
        assertTrue(ascii.contains("└───────┘"));
    }

    @Test
    @DisplayName("Masks dealer hole card when hideSecondCard is true")
    void formatsHiddenHoleCard() {
        List<Card> cards = List.of(
                new Card(Suit.HEARTS, Rank.KING),
                new Card(Suit.CLUBS, Rank.FIVE)
        );

        String ascii = CardAsciiFormatter.formatHand(cards, true);
        assertTrue(ascii.contains("│ ?   ? │"));
        assertTrue(ascii.contains("│   ?   │"));
    }

    @Test
    @DisplayName("Handles empty and null hands gracefully")
    void handlesEmptyHand() {
        assertEquals("(No cards)", CardAsciiFormatter.formatHand(List.of(), false));
        assertEquals("(No cards)", CardAsciiFormatter.formatHand(null, false));
    }
}
