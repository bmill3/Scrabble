package scrabble.util;

import scrabble.model.*;

import static scrabble.util.BoardFormat.*;

import java.util.List;

public class GridFactory {
    private GridFactory() {
    }

    public static LettersGrid buildLetters(List<String[]> rows) {
        int N = rows.size();
        LettersGrid g = new LettersGrid(N);
        for (int r = 0; r < N; r++) {
            String[] row = rows.get(r);
            for (int c = 0; c < N; c++) {
                String token = row[c];
                if (isLetterToken(token)) {
                    g.grid[r][c] = letterOf(token);
                } else {
                    g.grid[r][c] = 0;
                }
            }
        }
        return g;
    }

    /**
     * Premiums taken from ORIGINAL board only for empty cells.
     */
    public static PremiumGrid buildPremiumsFromOriginal(List<String[]> original) {
        int N = original.size();
        PremiumGrid p = new PremiumGrid(N);
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                String tok = original.get(r)[c];

                // Default NONE
                p.W[r][c] = WordMultiplier.NONE;
                p.L[r][c] = LetterMultiplier.NONE;

                if (isPremium(tok)) {
                    char wl = tok.charAt(0);
                    char ll = tok.charAt(1);

                    p.W[r][c] = switch (wl) {
                        case '2' -> WordMultiplier.DOUBLE;
                        case '3' -> WordMultiplier.TRIPLE;
                        default -> WordMultiplier.NONE;
                    };
                    p.L[r][c] = switch (ll) {
                        case '2' -> LetterMultiplier.DOUBLE;
                        case '3' -> LetterMultiplier.TRIPLE;
                        default -> LetterMultiplier.NONE;
                    };
                }
            }
        }
        return p;
    }
}
