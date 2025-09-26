package scrabble.model;

public static final class LettersGrid implements Letters {
    final int N;
    final char[][] grid;

    LettersGrid(int N) {
        this.N = N;
        this.grid = new char[N][N];
    }

    @Override
    public int N() {return N;}

    @Override
    public boolean has(int r, int c) { return grid[r][c] != 0; }

    @Override
    public char at(int r, int c) { return grid[r][c]; }
}
