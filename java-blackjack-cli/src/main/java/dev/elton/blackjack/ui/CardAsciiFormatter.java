package dev.elton.blackjack.ui;

import dev.elton.blackjack.model.Card;

import java.util.List;

/**
 * Pure utility rendering a list of cards side-by-side in box-drawing ASCII art.
 */
public final class CardAsciiFormatter {

    private CardAsciiFormatter() {
    }

    public static String formatHand(List<Card> cards, boolean hideSecondCard) {
        if (cards == null || cards.isEmpty()) {
            return "(No cards)";
        }

        int size = cards.size();
        String[] line1 = new String[size];
        String[] line2 = new String[size];
        String[] line3 = new String[size];
        String[] line4 = new String[size];
        String[] line5 = new String[size];

        for (int i = 0; i < size; i++) {
            if (i == 1 && hideSecondCard) {
                line1[i] = "┌───────┐";
                line2[i] = "│ ?   ? │";
                line3[i] = "│   ?   │";
                line4[i] = "│ ?   ? │";
                line5[i] = "└───────┘";
            } else {
                Card card = cards.get(i);
                String rank = card.getRank().getLabel();
                String suit = card.getSuit().getSymbol();

                String leftRank = String.format("%-2s", rank);
                String rightRank = String.format("%2s", rank);

                line1[i] = "┌───────┐";
                line2[i] = "│ " + leftRank + "    │";
                line3[i] = "│   " + suit + "   │";
                line4[i] = "│    " + rightRank + " │";
                line5[i] = "└───────┘";
            }
        }

        return String.join(" ", line1) + "\n"
                + String.join(" ", line2) + "\n"
                + String.join(" ", line3) + "\n"
                + String.join(" ", line4) + "\n"
                + String.join(" ", line5);
    }
}
