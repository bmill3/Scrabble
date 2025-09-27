package scrabble.util;

import scrabble.model.*;

import static scrabble.util.BoardFormat.*;

import java.util.List;

/**
 * Factory class for constructing grid representations of a Scrabble board.
 * <p>
 * Provides static methods to derive:
 * <ul>
 *   <li>{@link LettersGrid} – the grid of placed tiles (letters only).</li>
 *   <li>{@link PremiumGrid} – the grid of word/letter multipliers
 *       (premiums, taken from the original board definition).</li>
 * </ul>
 * <p>
 * This class is a pure utility and cannot be instantiated.
 */
public class GridFactory {
    private GridFactory() { }

    /**
     * Builds a grid of placed letters from a tokenized board.
     * <p>
     * Each entry in {@code rows} is a two-character token. If the token
     * represents a placed letter, the grid cell is set to that letter;
     * otherwise the grid cell is set to zero (empty).
     *
     * @param rows the tokenized board state, where each row is a
     *             {@code String[]} of cell tokens.
     * @return a {@link LettersGrid} with non-empty cells filled with letters,
     *         and empty cells filled with {@code 0}.
     */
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
     * Builds a grid of word and letter multipliers (premiums) based on the
     * original board definition.
     * <p>
     * Premiums are taken only from the original unplayed board and are ignored
     * for any cells that later contain a tile. Both word and letter multipliers
     * are initialized to {@link WordMultiplier#NONE} and
     * {@link LetterMultiplier#NONE} unless explicitly defined by the token.
     *
     * @param original the original tokenized board state, before any tiles
     *                 were placed.
     * @return a {@link PremiumGrid} with word and letter multipliers populated
     *         according to the original board layout.
     */
    public static PremiumGrid buildPremiumsFromOriginal(List<String[]> original) {
        int N = original.size();
        PremiumGrid p = new PremiumGrid(N);
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                String tok = original.get(r)[c];

                // Default: no multipliers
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
