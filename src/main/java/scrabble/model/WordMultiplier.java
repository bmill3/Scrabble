package scrabble.model;

public enum WordMultiplier {
    NONE(1),
    DOUBLE(2),
    TRIPLE(3),
    QUADRUPLE(4);

    final int x;
    WordMultiplier(int x) { this.x = x; }
}
