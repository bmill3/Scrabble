package scrabble.util;

import java.util.Set;

public final class BoardFormat {

    private BoardFormat(){}

    public static final Set<String> PREMIUMS = Set.of("..", "2.", ".2", "3.", ".3");

    public static boolean isPremium(String t) { return PREMIUMS.contains(t); }

    public static boolean isLetterToken(String t) {
        return t != null && t.length() == 1 && Character.isLetter(t.charAt(0));
    }
}
