package scrabble.util;

import java.util.Set;

public final class BoardFormat {

    private BoardFormat(){}

    // two-char tokens only
    public static final Set<String> PREMIUMS = Set.of("..", "2.", ".2", "3.", ".3", "4.", ".4");

    public static boolean isPremium(String t) { return t != null && t.length() == 2 && PREMIUMS.contains(t); }

    /** A board tile token is " X": left is space, right is the letter */
    public static boolean isLetterToken(String t) {
        return t != null
                && t.length() == 2
                && t.charAt(0) == ' '
                && Character.isLetter(t.charAt(1));
    }

    public static char letterOf(String t) { return Character.toLowerCase(t.charAt(1)); }
}
