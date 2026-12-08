package dev.elton.blackjack.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Human participant managing an exact BigDecimal chip balance and active wager.
 */
public class HumanPlayer extends Player {
    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private BigDecimal chipBalance;
    private BigDecimal currentBet;

    public HumanPlayer(String name, BigDecimal initialBalance) {
        super(name);
        Objects.requireNonNull(initialBalance, "Initial balance must not be null.");
        BigDecimal scaled = scale(initialBalance);
        this.chipBalance = scaled.compareTo(ZERO) < 0 ? ZERO : scaled;
        this.currentBet = ZERO;
    }

    private static BigDecimal scale(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getChipBalance() {
        return chipBalance;
    }

    public BigDecimal getCurrentBet() {
        return currentBet;
    }

    public boolean hasActiveBet() {
        return currentBet.compareTo(ZERO) > 0;
    }

    public boolean hasChips() {
        return chipBalance.compareTo(ZERO) > 0;
    }

    public boolean placeBet(BigDecimal amount) {
        if (amount == null) {
            return false;
        }
        BigDecimal wager = scale(amount);
        if (wager.compareTo(ZERO) <= 0 || wager.compareTo(chipBalance) > 0) {
            return false;
        }
        this.currentBet = wager;
        this.chipBalance = scale(this.chipBalance.subtract(wager));
        return true;
    }

    public void payout(BigDecimal multiplier) {
        Objects.requireNonNull(multiplier, "Multiplier must not be null.");
        BigDecimal reward = scale(this.currentBet.multiply(multiplier));
        this.chipBalance = scale(this.chipBalance.add(reward));
        this.currentBet = ZERO;
    }

    public void refundBet() {
        this.chipBalance = scale(this.chipBalance.add(this.currentBet));
        this.currentBet = ZERO;
    }

    public void loseBet() {
        this.currentBet = ZERO;
    }
}
