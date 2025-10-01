package scrabble.model;

import scrabble.model.dto.Tile;

public final class TileGrid {
    private final Tile[][] grid;

    public TileGrid(int gridSize) {
        this.grid = new Tile[gridSize][gridSize];
    }

    /** Place a tile object at (r,c). */
    public void setTile(int r, int c, Tile tile) {
        grid[r][c] = tile;
    }

    /** Convenience overload. */
    public void setTile(int r, int c, char letter, int points, boolean blank) {
        grid[r][c] = new Tile(letter, points, blank);
    }

    public Tile getTile(int r, int c) { return grid[r][c]; }
    public int getDimension() { return grid.length; }
    public boolean hasLetter(int r, int c) { return grid[r][c] != null; }
    public char getLetter(int r, int c) { return grid[r][c].letter(); }
    public int getGridSize() { return grid.length; }
}
