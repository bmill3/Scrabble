package scrabble.model;

import scrabble.util.BoardFormat;

import java.util.List;

/** Pure checks for `a` vs `b` token-level compatibility and delta extraction. */
public final class Compatibility {
    private Compatibility() {}

    public record Result(boolean compatible, String message) { }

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
                if (aLet && bLet && a.charAt(1) != b.charAt(1)) {
                    return new Result(false, String.format(
                            "Incompatible boards: tile changed at (%d, %d)", r, c));
                }
            }
        }
        return new Result(true, null);
    }

    /**
     * True if second has at least one new letter where first had no letter.
     * @param first item to compare.
     * @param second second item to compare.
     * @return true if second has at least one new letter where first had no letter.
     */
    public static boolean hasDelta(List<String[]> first, List<String[]> second) {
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

    public static String buildPlacementLine(List<String[]> first, List<String[]> second) {
        StringBuilder sb = new StringBuilder("play is");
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
