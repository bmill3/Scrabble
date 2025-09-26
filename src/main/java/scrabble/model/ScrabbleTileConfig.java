package scrabble.model;

public enum ScrabbleTileConfig {
    BLANK('*', 0, 2),
    E('e', 1, 12),
    A('a', 1, 9),
    I('i', 1, 9),
    O('o', 1, 8),
    N('n', 1, 6),
    R('r', 1, 6),
    T('t', 1, 6),
    L('l', 1, 4),
    S('s', 1, 4),
    U('u', 1, 4),
    D('d', 2, 4),
    G('g', 2, 3),
    B('b', 3, 2),
    C('c', 3, 2),
    M('m', 3, 2),
    P('p', 3, 2),
    F('f', 4, 2),
    H('h', 4, 2),
    V('v', 4, 2),
    W('w', 4, 2),
    Y('y', 4, 2),
    K('k', 5, 1),
    J('j', 8, 1),
    X('x', 8, 1),
    Q('q', 10, 1),
    Z('z', 10, 1);

    private final char letter;
    private final int points;
    private final int frequency;

    ScrabbleTileConfig(char letter, int points, int frequency) {
        this.letter = letter;
        this.points = points;
        this.frequency = frequency;
    }

    public char letter()     { return letter; }
    public int points()      { return points; }
    public int frequency()   { return frequency; }
}
