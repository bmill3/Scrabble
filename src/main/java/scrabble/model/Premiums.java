package scrabble.model;

/**
 * Premiums observed on the ORIGINAL board A for empty cells only
 */
public interface Premiums {
    int N();
    WordMultiplier word(int r, int c);
    LetterMultiplier letter(int r, int c);
}
