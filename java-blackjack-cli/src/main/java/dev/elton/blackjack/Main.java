package dev.elton.blackjack;

import dev.elton.blackjack.model.Card;
import dev.elton.blackjack.model.HumanPlayer;
import dev.elton.blackjack.service.BlackjackGameService;
import dev.elton.blackjack.service.BlackjackGameService.PlayerResult;
import dev.elton.blackjack.ui.ConsoleUI;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * CLI entrypoint for multiplayer Blackjack (2 players vs. Dealer).
 */
public class Main {

    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("100.00");
    private static final int PLAYER_COUNT = 2;

    public static void main(String[] args) {
        ConsoleUI ui = new ConsoleUI();
        try {
            ui.showHeader();
            List<String> names = ui.promptPlayerNames(PLAYER_COUNT);
            BlackjackGameService game = new BlackjackGameService(names, INITIAL_BALANCE);

            while (true) {
                boolean anyPlayerWithChips = game.getPlayers().stream().anyMatch(HumanPlayer::hasChips);
                if (!anyPlayerWithChips) {
                    ui.showMessage("All players are out of chips. Game over!");
                    break;
                }

                List<BigDecimal> bets = new ArrayList<>(PLAYER_COUNT);
                boolean anyBetPlaced = false;

                for (HumanPlayer player : game.getPlayers()) {
                    if (player.hasChips()) {
                        BigDecimal bet = ui.promptBet(player);
                        bets.add(bet);
                        if (bet.compareTo(BigDecimal.ZERO) > 0) {
                            anyBetPlaced = true;
                        }
                    } else {
                        bets.add(BigDecimal.ZERO);
                        ui.showMessage(player.getName() + " has no chips remaining and sits out this round.");
                    }
                }

                if (!anyBetPlaced) {
                    ui.showMessage("\nNo bets placed. Ending session. Goodbye!");
                    break;
                }

                if (!game.startRound(bets)) {
                    ui.showMessage("Could not start round with the provided bets.");
                    continue;
                }

                ui.showTable(game.getPlayers(), game.getDealer(), true);

                for (HumanPlayer player : game.getPlayers()) {
                    if (!player.hasActiveBet()) {
                        continue;
                    }
                    if (player.isBlackjack()) {
                        ui.showMessage("\n" + player.getName() + " hit a Natural Blackjack!");
                        continue;
                    }

                    ui.showMessage("\n--- " + player.getName() + "'s Turn ---");
                    while (!player.isBust()) {
                        char action = ui.promptAction(player);
                        if (action == '1') {
                            Card drawn = game.hit(player);
                            if (drawn != null) {
                                ui.showDrawnCard(player, drawn);
                            }
                            ui.showTable(game.getPlayers(), game.getDealer(), true);
                            if (player.isBust()) {
                                ui.showMessage(player.getName() + " busted over 21!");
                                break;
                            }
                        } else {
                            ui.showMessage(player.getName() + " stands.");
                            break;
                        }
                    }
                }

                if (game.hasActiveStandingPlayer()) {
                    ui.showMessage("\nRunning Dealer turn...");
                    game.playDealerTurn();
                }

                ui.showTable(game.getPlayers(), game.getDealer(), false);
                List<PlayerResult> results = game.evaluateRound();
                ui.showRoundResults(results);
            }
        } finally {
            ui.close();
        }
    }
}
