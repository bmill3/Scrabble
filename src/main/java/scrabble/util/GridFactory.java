package scrabble.util;

import scrabble.model.*;
import scrabble.model.dto.Tile;

import static scrabble.util.BoardFormat.*;

import java.io.IOException;
import java.util.List;

/**
 * Factory class for constructing grid representations of a Scrabble board.
 * <p>
 * Provides static methods to derive:
 * <ul>
 *   <li>{@link TileGrid} – the grid of placed tiles (letters only).</li>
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
     * @return a {@link TileGrid} with non-empty cells filled with letters,
     *         and empty cells filled with {@code 0}.
     */
//    public static TileGrid buildLetters(List<String[]> rows) {
//        int N = rows.size();
//        TileGrid g = new TileGrid(N, rows.size());
//        for (int r = 0; r < N; r++) {
//            String[] row = rows.get(r);
//            for (int c = 0; c < N; c++) {
//                String token = row[c];
//                if (isLetterToken(token)) {
//                    g.getTile(r, c).letter() = letterOf(token);
//                } else {
//                    g.grid[r][c] = 0;
//                }
//            }
//        }
//        return g;
//    }

    /**
     * Build a TileGrid from tokenized rows. Tokens that represent a placed letter
     * become a Tile; everything else remains empty.
     *
     * Reads letter points from the runtime tileset file (TileSet.fromFile()).
     */
    public static TileGrid buildTiles(List<String[]> rows) throws IOException {
        TileSet tileset = TileSet.fromFile();   // uses your hardcoded path internally
        int n = rows.size();
        TileGrid grid = new TileGrid(n);

        for (int r = 0; r < n; r++) {
            String[] row = rows.get(r);
            for (int c = 0; c < n; c++) {
                String token = row[c];
                if (isLetterToken(token)) {
                    char letter = letterOf(token);           // e.g., 'A' or '*'
                    int points = tileset.pointOf(letter);    // from column 2
                    boolean blank = (letter == '*');         // star stays star
                    grid.setTile(r, c, new Tile(letter, points, blank));
                }
            }
        }
        return grid;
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

    public static PremiumGrid buildPremiums(int existingBoardSize) {
        String SMALL_BOARD_PATH = "dictionaries_and_examples/small_board.txt";
        String SCRABBLE_BOARD_PATH = "dictionaries_and_examples/scrabble_board.txt";
        String SUPERSCRABBLE_BOARD_PATH = "dictionaries_and_examples/superscrabble_board.txt";
        String BOARD_PATH = "dictionaries_and_examples/small_board.txt";

        // toggle config board path based on current board size at runtime
        switch(existingBoardSize) {
            case 7 -> BOARD_PATH = SMALL_BOARD_PATH;
            case 15 -> BOARD_PATH = SCRABBLE_BOARD_PATH;
            case 21 -> BOARD_PATH = SUPERSCRABBLE_BOARD_PATH;
        }

        // parse the board with overloaded method (contrary to how the console IO version performs this sequence).
        BoardParser bp = new BoardParser();
        bp.setInitialBoardConfig(BOARD_PATH);
        bp.setAllRowsHavePairedStringElements();
        List<String[]> rawBoard = bp.getAllRowsHavePairedStringElements();

        // build PremiumGrid W[][] only contains enums of the type WordMultiplier, L[][] contains enums of LetterMultiplier
            PremiumGrid p = new PremiumGrid(existingBoardSize);
            for (int r = 0; r < p.N(); r++) {
                for (int c = 0; c < p.N(); c++) {
                    switch (rawBoard.get(r)[c]) {
                        // letter multipliers
                        case ".2" -> {
                            p.L[r][c] = LetterMultiplier.DOUBLE;
                            p.W[r][c] = WordMultiplier.NONE;
                        }
                        case ".3" -> {
                            p.L[r][c] = LetterMultiplier.TRIPLE;
                            p.W[r][c] = WordMultiplier.NONE;
                        }
                        case ".4" -> {
                            p.L[r][c] = LetterMultiplier.QUADRUPLE;
                            p.W[r][c] = WordMultiplier.NONE;
                        }

                        // word multipliers
                        case "2." -> {
                            p.W[r][c] = WordMultiplier.DOUBLE;
                            p.L[r][c] = LetterMultiplier.NONE;
                        }
                        case "3." -> {
                            p.W[r][c] = WordMultiplier.TRIPLE;
                            p.L[r][c] = LetterMultiplier.NONE;
                        }
                        case "4." -> {
                            p.W[r][c] = WordMultiplier.QUADRUPLE;
                            p.L[r][c] = LetterMultiplier.NONE;
                        }
                        // no word or letter multiplier
                        default -> {
                            p.L[r][c] = LetterMultiplier.NONE;
                            p.W[r][c] = WordMultiplier.NONE;
                        }
                    }
                }
            }
            return p;
        }
}
