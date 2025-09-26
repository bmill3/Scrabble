package scrabble.model;

public final class LettersGrid implements Letters {
    public final int N;
    public final char[][] grid;

    public LettersGrid(int N) {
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
