package dev.elton.blackjack.ui;

import dev.elton.blackjack.model.Card;
import dev.elton.blackjack.model.Dealer;
import dev.elton.blackjack.model.HumanPlayer;
import dev.elton.blackjack.service.BlackjackGameService.PlayerResult;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Interactive terminal presentation layer for multiplayer Blackjack.
 */
public class ConsoleUI {

    private final Scanner scanner;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
    }

    public void showHeader() {
        System.out.println("==================================================================");
        System.out.println("          MULTIPLAYER BLACKJACK (21) - JAVA 17 CLI                ");
        System.out.println("==================================================================");
        System.out.println(" Rules:");
        System.out.println("  - Reach 21 or beat the Dealer without busting.");
        System.out.println("  - Ace counts as 11 or 1 dynamically; J/Q/K count as 10.");
        System.out.println("  - Dealer hits under 17 and stands on 17+.");
        System.out.println("  - Natural Blackjack pays 3:2 (2.5x).");
        System.out.println("==================================================================\n");
    }

    public List<String> promptPlayerNames(int count) {
        List<String> names = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            System.out.printf("Enter Player %d name: ", i);
            String name = scanner.nextLine().trim();
            names.add(name.isEmpty() ? "Player " + i : name);
        }
        System.out.println();
        return names;
    }

    public BigDecimal promptBet(HumanPlayer player) {
        while (true) {
            System.out.printf("%s (Balance: $%.2f) - Enter bet (0 to sit out): $",
                    player.getName(), player.getChipBalance());
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                BigDecimal bet = new BigDecimal(line);
                if (bet.compareTo(BigDecimal.ZERO) == 0) {
                    return BigDecimal.ZERO;
                }
                if (bet.compareTo(BigDecimal.ZERO) > 0 && bet.compareTo(player.getChipBalance()) <= 0) {
                    return bet;
                }
                System.out.println("Invalid bet. Must be > 0 and <= your balance.\n");
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid numeric amount.\n");
            }
        }
    }

    public void showTable(List<HumanPlayer> players, Dealer dealer, boolean hideDealerHoleCard) {
        System.out.println("\n==================================================================");
        System.out.println("                             TABLE                                ");
        System.out.println("==================================================================");

        System.out.print(" DEALER: ");
        if (hideDealerHoleCard) {
            System.out.println("[Upcard visible, hole card hidden]");
        } else {
            System.out.println("Total: " + dealer.getScore() + " pts");
        }
        System.out.println(CardAsciiFormatter.formatHand(dealer.getHand().getCards(), hideDealerHoleCard));
        System.out.println();

        for (HumanPlayer player : players) {
            if (!player.hasActiveBet() && player.getHand().size() == 0) {
                System.out.printf(" %s (Balance: $%.2f | Sat out)%n%n",
                        player.getName().toUpperCase(), player.getChipBalance());
                continue;
            }
            String badge = player.isBust() ? " [BUST]" : (player.isBlackjack() ? " [BLACKJACK]" : "");
            System.out.printf(" %s (Balance: $%.2f | Total: %d pts)%s%n",
                    player.getName().toUpperCase(), player.getChipBalance(), player.getScore(), badge);
            System.out.println(CardAsciiFormatter.formatHand(player.getHand().getCards(), false));
            System.out.println();
        }
        System.out.println("==================================================================");
    }

    public char promptAction(HumanPlayer player) {
        while (true) {
            System.out.printf("%n%s's turn (Total: %d pts) | [1] Hit | [2] Stand | Choice: ",
                    player.getName(), player.getScore());
            String input = scanner.nextLine().trim();
            if ("1".equals(input) || "h".equalsIgnoreCase(input)) {
                return '1';
            }
            if ("2".equals(input) || "s".equalsIgnoreCase(input)) {
                return '2';
            }
            System.out.println("Invalid choice. Enter 1 (Hit) or 2 (Stand).");
        }
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showDrawnCard(HumanPlayer player, Card card) {
        System.out.println(player.getName() + " drew: " + card);
    }

    public void showRoundResults(List<PlayerResult> results) {
        System.out.println("\n==================================================================");
        System.out.println("                         ROUND RESULTS                            ");
        System.out.println("==================================================================");
        for (PlayerResult result : results) {
            System.out.printf(" %-15s : %-38s (Balance: $%.2f)%n",
                    result.player().getName(),
                    result.outcome().getMessage(),
                    result.player().getChipBalance());
        }
        System.out.println("==================================================================\n");
    }

    public void close() {
        scanner.close();
    }
}
