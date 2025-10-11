package scrabble.model;

/**
 * Initially built to hold the computer players rack or tiles
 * for the solver.jar implementation.
 * <p/>
 * This implementation (higher upstream) will likely need to
 * be adapted for the Scrabble GUI version because we will be
 * tracking two decks instead of one.
 */
public final class Rack {
    private final int[] cnt = new int[26];
    private int blanks = 0;

    public Rack(String letters) {
        for (char raw : letters.toCharArray()) {
            char c = Character.toLowerCase(raw);
            if (c == '*') blanks++;
            else if ('a' <= c && c <= 'z') cnt[c - 'a']++;
        }
    }

    /** Try to take a specific concrete letter (not a blank). */
    public boolean takeLetter(char ch) {
        int k = ch - 'a';
        if (k < 0 || k >= 26) return false;
        if (cnt[k] > 0) { cnt[k]--; return true; }
        return false;
    }

    /** Try to take a blank to represent some letter. */
    public boolean takeBlank() {
        if (blanks > 0) { blanks--; return true; }
        return false;
    }

    public void putBackLetter(char ch) {
        int k = ch - 'a';
        if (0 <= k && k < 26) cnt[k]++;
    }

    public void putBackBlank() { blanks++; }

    public int blanks() { return blanks; }

    public boolean hasAny() {
        for (int x : cnt) if (x > 0) return true;
        return blanks > 0;
    }
}

