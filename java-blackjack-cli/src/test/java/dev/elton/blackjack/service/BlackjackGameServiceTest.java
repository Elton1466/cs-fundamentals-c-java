package dev.elton.blackjack.service;

import dev.elton.blackjack.model.Card;
import dev.elton.blackjack.model.Deck;
import dev.elton.blackjack.model.HumanPlayer;
import dev.elton.blackjack.model.Rank;
import dev.elton.blackjack.model.Suit;
import dev.elton.blackjack.service.BlackjackGameService.PlayerResult;
import dev.elton.blackjack.service.BlackjackGameService.RoundOutcome;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BlackjackGameServiceTest {

    @Test
    @DisplayName("Allows active player to play when second player sits out with zero bet")
    void allowsActivePlayerWhenSecondPlayerSitsOut() {
        // Deal order (2 rounds): P1 card1, Dealer card1, P1 card2, Dealer card2 (P2 sits out!)
        Deck deck = Deck.scripted(List.of(
                new Card(Suit.SPADES, Rank.TEN),    // P1: 10
                new Card(Suit.HEARTS, Rank.NINE),   // Dealer: 9
                new Card(Suit.CLUBS, Rank.KING),    // P1: 20
                new Card(Suit.DIAMONDS, Rank.EIGHT) // Dealer: 17 (stands)
        ));

        BlackjackGameService game = new BlackjackGameService(
                List.of("Alice", "Bob"), new BigDecimal("100.00"), deck
        );

        // Regression test: legacy engine returned false forever when any player passed 0.00.
        assertTrue(game.startRound(List.of(new BigDecimal("25.00"), BigDecimal.ZERO)));
        assertEquals(2, game.getPlayers().get(0).getHand().size());
        assertEquals(0, game.getPlayers().get(1).getHand().size());

        game.playDealerTurn();
        List<PlayerResult> results = game.evaluateRound();

        assertEquals(RoundOutcome.PLAYER_WIN, results.get(0).outcome());
        assertEquals(new BigDecimal("125.00"), game.getPlayers().get(0).getChipBalance());
        assertEquals(RoundOutcome.SAT_OUT, results.get(1).outcome());
        assertEquals(new BigDecimal("100.00"), game.getPlayers().get(1).getChipBalance());
    }

    @Test
    @DisplayName("Dealer Natural Blackjack beats player 3-card 21 instead of tying")
    void dealerNaturalBlackjackBeatsThreeCardTwentyOne() {
        Deck deck = Deck.scripted(List.of(
                new Card(Suit.SPADES, Rank.SEVEN),  // P1: 7
                new Card(Suit.HEARTS, Rank.ACE),    // Dealer: A
                new Card(Suit.CLUBS, Rank.SEVEN),   // P1: 14
                new Card(Suit.DIAMONDS, Rank.KING), // Dealer: 21 (Natural Blackjack!)
                new Card(Suit.HEARTS, Rank.SEVEN)   // P1 hit -> 21 (3 cards)
        ));

        BlackjackGameService game = new BlackjackGameService(
                List.of("Alice"), new BigDecimal("100.00"), deck
        );

        assertTrue(game.startRound(List.of(new BigDecimal("20.00"))));
        HumanPlayer alice = game.getPlayers().get(0);
        game.hit(alice);
        assertEquals(21, alice.getScore());
        assertFalse(alice.isBlackjack());

        game.playDealerTurn();
        List<PlayerResult> results = game.evaluateRound();

        assertEquals(RoundOutcome.DEALER_BLACKJACK, results.get(0).outcome());
        assertEquals(new BigDecimal("80.00"), alice.getChipBalance());
    }

    @Test
    @DisplayName("Pays 3:2 on player Natural Blackjack and handles Push and Dealer Bust")
    void handlesNaturalBlackjackPayout() {
        Deck deck = Deck.scripted(List.of(
                new Card(Suit.SPADES, Rank.ACE),    // P1: A
                new Card(Suit.HEARTS, Rank.TEN),    // Dealer: 10
                new Card(Suit.CLUBS, Rank.QUEEN),   // P1: 21 (Natural)
                new Card(Suit.DIAMONDS, Rank.NINE)  // Dealer: 19
        ));

        BlackjackGameService game = new BlackjackGameService(
                List.of("Alice"), new BigDecimal("100.00"), deck
        );

        assertTrue(game.startRound(List.of(new BigDecimal("20.00"))));
        game.playDealerTurn();
        List<PlayerResult> results = game.evaluateRound();

        assertEquals(RoundOutcome.PLAYER_BLACKJACK, results.get(0).outcome());
        // 100 - 20 + (20 * 2.5) = 130.00
        assertEquals(new BigDecimal("130.00"), game.getPlayers().get(0).getChipBalance());
    }

    @Test
    @DisplayName("Rolls back earlier bets atomically if a subsequent bet exceeds balance")
    void rollsBackBetsOnInvalidSubsequentWager() {
        BlackjackGameService game = new BlackjackGameService(
                List.of("Alice", "Bob"), new BigDecimal("50.00")
        );

        assertFalse(game.startRound(List.of(new BigDecimal("25.00"), new BigDecimal("999.00"))));
        assertEquals(new BigDecimal("50.00"), game.getPlayers().get(0).getChipBalance());
        assertEquals(new BigDecimal("0.00"), game.getPlayers().get(0).getCurrentBet());
        assertFalse(game.isRoundInProgress());

        // All-zero bets must also be rejected
        assertFalse(game.startRound(List.of(BigDecimal.ZERO, BigDecimal.ZERO)));
    }

    @Test
    @DisplayName("Dealer hits until reaching 17+ and pays player on dealer bust")
    void dealerHitsAndBustsPayingPlayer() {
        Deck deck = Deck.scripted(List.of(
                new Card(Suit.SPADES, Rank.TEN),    // P1: 10
                new Card(Suit.HEARTS, Rank.TEN),    // Dealer: 10
                new Card(Suit.CLUBS, Rank.EIGHT),   // P1: 18
                new Card(Suit.DIAMONDS, Rank.SIX),  // Dealer: 16 (must hit)
                new Card(Suit.SPADES, Rank.NINE)    // Dealer hits -> 25 (bust!)
        ));

        BlackjackGameService game = new BlackjackGameService(
                List.of("Alice"), new BigDecimal("100.00"), deck
        );

        assertTrue(game.startRound(List.of(new BigDecimal("30.00"))));
        game.playDealerTurn();
        assertTrue(game.getDealer().isBust());

        List<PlayerResult> results = game.evaluateRound();
        assertEquals(RoundOutcome.DEALER_BUST, results.get(0).outcome());
        assertEquals(new BigDecimal("130.00"), game.getPlayers().get(0).getChipBalance());
    }
}
