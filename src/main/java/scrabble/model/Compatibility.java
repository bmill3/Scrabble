package scrabble.model;

import scrabble.util.BoardFormat;

import java.util.List;

/**
 * Utility class for verifying board compatibility and extracting deltas
 * between two board states at the token level.
 * <p>
 * A "token" is the two-character string representing either:
 * <ul>
 *   <li>a premium square (word/letter multiplier), or</li>
 *   <li>a letter tile placement.</li>
 * </ul>
 * <p>
 * This class is stateless and provides only pure checks. It cannot be instantiated.
 */
public final class Compatibility {
    private Compatibility() {}

    /**
     * Immutable result type for compatibility checks.
     *
     * @param compatible {@code true} if the boards are compatible, otherwise {@code false}.
     * @param message explanation string if incompatible, or {@code null} if compatible.
     */
    public record Result(boolean compatible, String message) { }

    /**
     * Compares two board states for compatibility at every cell.
     * <p>
     * Compatibility rules:
     * <ul>
     *   <li>Boards must have the same dimensions.</li>
     *   <li>Premium squares may not differ if both are premiums.</li>
     *   <li>Tiles may not be removed.</li>
     *   <li>Tiles may not be altered (letter must remain the same).</li>
     * </ul>
     *
     * @param first the baseline board state.
     * @param second the board state to compare against.
     * @return a {@link Result} indicating whether the boards are compatible and,
     *         if not, the reason for incompatibility.
     */
    public static Result check(List<String[]> first, List<String[]> second) {
        if (first.size() != second.size()) {
            return new Result(false, "Incompatible boards: different sizes");
        }
        int N = first.size();
        for (int r = 0; r < N; r++) {
            if (first.get(r).length != second.get(r).length) {
                return new Result(false, "Incompatible boards: different sizes");
            }
            for (int c = 0; c < N; c++) {
                String a = first.get(r)[c];
                String b = second.get(r)[c];
                boolean aPrem = BoardFormat.isPremium(a);
                boolean bPrem = BoardFormat.isPremium(b);
                boolean aLet = BoardFormat.isLetterToken(a);
                boolean bLet = BoardFormat.isLetterToken(b);

                // premium mismatch (both premiums but different)
                if (aPrem && bPrem && !a.equals(b)) {
                    return new Result(false, String.format(
                            "Incompatible boards: multiplier mismatch at: (%d, %d)", r, c));
                }

                // tile removed
                if (aLet && !bLet) {
                    return new Result(false, String.format(
                            "Incompatible boards: tile removed at (%d, %d)", r, c));
                }

                // tile changed
                if ((aLet && bLet) && (a.charAt(1) != b.charAt(1))) {
                    return new Result(false, String.format(
                            "Incompatible boards: tile changed at (%d, %d)", r, c));
                }
            }
        }
        return new Result(true, null);
    }

    /**
     * Determines whether the second board has at least one new tile
     * in a location where the first board had no tile.
     *
     * @param first the baseline board state.
     * @param second the board state to compare against.
     * @return {@code true} if {@code second} contains at least one newly placed tile,
     *         otherwise {@code false}.
     */
    public static boolean hasDelta(List<String[]> first, List<String[]> second) {
        // TODO: check for blank first grid. If so, second has to have two new moves. Then after there's at least two tiles in the board, a delta can be considered to be one new tile in addition to the pre existing tiles.
        int N = first.size();
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                boolean aLet = BoardFormat.isLetterToken(first.get(r)[c]);
                boolean bLet = BoardFormat.isLetterToken(second.get(r)[c]);
                if (!aLet && bLet) return true;
            }
        }
        return false;
    }

    /**
     * Builds a human-readable placement line that describes the tiles
     * newly added in the second board relative to the first.
     * <p>
     * Each new tile is reported in the form:
     * {@code "<letter> at (row, col)"}.
     *
     * @param first the baseline board state.
     * @param second the board state with new placements.
     * @return a string describing all new placements, or
     *         {@code "play is"} followed by nothing if none were added.
     */
    public static String buildPlacementLine(List<String[]> first, List<String[]> second) {
        StringBuilder sb = new StringBuilder("play is ");
        boolean starter = true;
        int N = first.size();
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                String a = first.get(r)[c];
                String b = second.get(r)[c];
                boolean aLet = BoardFormat.isLetterToken(a);
                boolean bLet = BoardFormat.isLetterToken(b);
                if (!aLet && bLet) {
                    if (!starter) sb.append(", ");
                    char ch = Character.toLowerCase(b.charAt(1));
                    sb.append(ch).append(" at (").append(r).append(", ").append(c).append(")");
                    starter = false;
                }
            }
        }
        return sb.toString();
    }
}
