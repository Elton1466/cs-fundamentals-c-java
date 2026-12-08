package dev.elton.blackjack.service;

import dev.elton.blackjack.model.Card;
import dev.elton.blackjack.model.Dealer;
import dev.elton.blackjack.model.Deck;
import dev.elton.blackjack.model.HumanPlayer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Multiplayer Blackjack rule engine decoupled from terminal I/O.
 */
public class BlackjackGameService {

    private static final BigDecimal BLACKJACK_PAYOUT_MULTIPLIER = new BigDecimal("2.5");
    private static final BigDecimal STANDARD_PAYOUT_MULTIPLIER = new BigDecimal("2.0");

    public enum RoundOutcome {
        PLAYER_BLACKJACK("Natural Blackjack! Paid 3:2 (2.5x)."),
        PLAYER_WIN("Player wins the round!"),
        DEALER_BLACKJACK("Dealer has Natural Blackjack."),
        DEALER_WIN("Dealer wins."),
        PLAYER_BUST("Busted over 21."),
        DEALER_BUST("Dealer busted! Player wins!"),
        PUSH("Push (tie) — bet refunded."),
        SAT_OUT("Sat out this round.");

        private final String message;

        RoundOutcome(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    public record PlayerResult(HumanPlayer player, RoundOutcome outcome) {}

    private final Deck deck;
    private final List<HumanPlayer> players;
    private final Dealer dealer;
    private boolean roundInProgress;

    public BlackjackGameService(List<String> playerNames, BigDecimal initialBalance) {
        this(playerNames, initialBalance, new Deck());
    }

    public BlackjackGameService(List<String> playerNames, BigDecimal initialBalance, Deck deck) {
        Objects.requireNonNull(playerNames, "Player names must not be null.");
        if (playerNames.isEmpty()) {
            throw new IllegalArgumentException("At least one player is required.");
        }
        this.deck = Objects.requireNonNull(deck, "Deck must not be null.");
        this.players = new ArrayList<>(playerNames.size());
        for (String name : playerNames) {
            this.players.add(new HumanPlayer(name, initialBalance));
        }
        this.dealer = new Dealer();
        this.roundInProgress = false;
    }

    public List<HumanPlayer> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public Dealer getDealer() {
        return dealer;
    }

    public Deck getDeck() {
        return deck;
    }

    public boolean isRoundInProgress() {
        return roundInProgress;
    }

    /**
     * Start a round with per-player bets. A zero bet means the player sits out this round.
     * At least one player must wager a positive amount. If any positive bet is invalid,
     * all previously placed bets in the call are rolled back atomically.
     */
    public boolean startRound(List<BigDecimal> bets) {
        if (bets == null || bets.size() != players.size()) {
            return false;
        }

        boolean anyPositiveBet = false;
        for (int i = 0; i < players.size(); i++) {
            BigDecimal bet = bets.get(i);
            if (bet == null || bet.compareTo(BigDecimal.ZERO) < 0) {
                rollbackBets(i);
                return false;
            }
            if (bet.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            if (!players.get(i).placeBet(bet)) {
                rollbackBets(i);
                return false;
            }
            anyPositiveBet = true;
        }

        if (!anyPositiveBet) {
            return false;
        }

        for (HumanPlayer player : players) {
            player.clearHand();
        }
        dealer.clearHand();

        for (int round = 0; round < 2; round++) {
            for (HumanPlayer player : players) {
                if (player.hasActiveBet()) {
                    player.receiveCard(deck.draw());
                }
            }
            dealer.receiveCard(deck.draw());
        }

        roundInProgress = true;
        return true;
    }

    private void rollbackBets(int count) {
        for (int j = 0; j < count; j++) {
            if (players.get(j).hasActiveBet()) {
                players.get(j).refundBet();
            }
        }
    }

    public Card hit(HumanPlayer player) {
        if (!roundInProgress || player == null || !player.hasActiveBet() || player.isBust()) {
            return null;
        }
        Card drawn = deck.draw();
        player.receiveCard(drawn);
        return drawn;
    }

    public boolean hasActiveStandingPlayer() {
        for (HumanPlayer player : players) {
            if (player.hasActiveBet() && !player.isBust()) {
                return true;
            }
        }
        return false;
    }

    public void playDealerTurn() {
        if (hasActiveStandingPlayer()) {
            while (dealer.shouldHit()) {
                dealer.receiveCard(deck.draw());
            }
        }
        roundInProgress = false;
    }

    public List<PlayerResult> evaluateRound() {
        roundInProgress = false;
        List<PlayerResult> results = new ArrayList<>(players.size());
        int dealerScore = dealer.getScore();
        boolean dealerNaturalBlackjack = dealer.isBlackjack();

        for (HumanPlayer player : players) {
            if (!player.hasActiveBet()) {
                results.add(new PlayerResult(player, RoundOutcome.SAT_OUT));
                continue;
            }

            int playerScore = player.getScore();
            boolean playerNaturalBlackjack = player.isBlackjack();
            RoundOutcome outcome;

            if (player.isBust()) {
                player.loseBet();
                outcome = RoundOutcome.PLAYER_BUST;
            } else if (playerNaturalBlackjack && !dealerNaturalBlackjack) {
                player.payout(BLACKJACK_PAYOUT_MULTIPLIER);
                outcome = RoundOutcome.PLAYER_BLACKJACK;
            } else if (dealerNaturalBlackjack && !playerNaturalBlackjack) {
                player.loseBet();
                outcome = RoundOutcome.DEALER_BLACKJACK;
            } else if (dealer.isBust()) {
                player.payout(STANDARD_PAYOUT_MULTIPLIER);
                outcome = RoundOutcome.DEALER_BUST;
            } else if (playerScore > dealerScore) {
                player.payout(STANDARD_PAYOUT_MULTIPLIER);
                outcome = RoundOutcome.PLAYER_WIN;
            } else if (dealerScore > playerScore) {
                player.loseBet();
                outcome = RoundOutcome.DEALER_WIN;
            } else {
                player.refundBet();
                outcome = RoundOutcome.PUSH;
            }

            results.add(new PlayerResult(player, outcome));
        }

        return results;
    }
}
