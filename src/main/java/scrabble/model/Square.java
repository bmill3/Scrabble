package scrabble.model;

/**
 * Immutable model of an <em>unoccupied</em> Scrabble board square (premium only).
 * <p>
 * This type decodes a two-character board token where the left char encodes the
 * <strong>word</strong> multiplier and the right char encodes the <strong>letter</strong> multiplier:
 * <ul>
 *   <li><code>'.'</code> → 1× (NONE)</li>
 *   <li><code>'2'</code> → 2× (DOUBLE)</li>
 *   <li><code>'3'</code> → 3× (TRIPLE)</li>
 * </ul>
 * Example tokens: <code>"3."</code> (triple-word), <code>".2"</code> (double-letter), <code>".."</code> (normal).
 * <p>
 * <strong>Scope:</strong> This class represents premium squares only and assumes the cell is empty; it does
 * not model tiles.
 * <p>
 * <strong>Immutability / Thread-safety:</strong> All fields are final; instances are safe to share.
 */
public class Square {
    /** Always {@code false} for this premium-only variant. */
    private final boolean isOccupied;
    /** Word multiplier decoded from the token's left character. Never {@code null}. */
    private final WordMultiplier wordMultiplier;
    /** Letter multiplier decoded from the token's right character. Never {@code null}. */
    private final LetterMultiplier letterMultiplier;

    /**
     * Constructs an unoccupied premium square from a two-character board token.
     * <p>
     * Left (<code>l</code>) = word multiplier; right (<code>r</code>) = letter multiplier.
     *
     * @param l the token’s left char (must be one of <code>{'.','2','3'}</code>)
     * @param r the token’s right char (must be one of <code>{'.','2','3'}</code>)
     * @throws IllegalArgumentException if either char is not one of <code>{'.','2','3'}</code>
     */
    public Square(char l, char r) {
        this.isOccupied = false;

        this.wordMultiplier = switch (l) {
            case '.' -> WordMultiplier.NONE;
            case '2' -> WordMultiplier.DOUBLE;
            case '3' -> WordMultiplier.TRIPLE;
            default -> throw new IllegalArgumentException("Bad word multiplier char: " + l);
        };

        this.letterMultiplier = switch (r) {
            case '.' -> LetterMultiplier.NONE;
            case '2' -> LetterMultiplier.DOUBLE;
            case '3' -> LetterMultiplier.TRIPLE;
            default -> throw new IllegalArgumentException("Bad letter multiplier char: " + r);
        };
    }

    /**
     * Returns whether this square currently holds a tile.
     * <p>
     * For this premium-only variant the answer is always {@code false}.
     */
    public boolean isOccupied() { return this.isOccupied; }

    /**
     * Returns this cell’s word multiplier (from the token’s left char).
     * Never {@code null}. {@link WordMultiplier#NONE} means 1×, {@link WordMultiplier#DOUBLE} = 2×,
     * {@link WordMultiplier#TRIPLE} = 3×.
     */
    public WordMultiplier getWordMultiplier() { return this.wordMultiplier; }

    /**
     * Returns this cell’s letter multiplier (from the token’s right char).
     * Never {@code null}. {@link LetterMultiplier#NONE} means 1×, {@link LetterMultiplier#DOUBLE} = 2×,
     * {@link LetterMultiplier#TRIPLE} = 3×.
     */
    public LetterMultiplier getLetterMultiplier() { return this.letterMultiplier; }

    @Override
    public String toString() {
        return "Square{WM=" + wordMultiplier + ", LM=" + letterMultiplier + '}';
    }
}
