package scrabble.model;

public enum LetterMultiplier {
    NONE(1),
    DOUBLE(2),
    TRIPLE(3),
    QUADRUPLE(4);

    final int x;
    LetterMultiplier(int x) { this.x = x; }
}
