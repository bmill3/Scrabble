package scrabble.model.dto;

/**
 * Let: x <- vertical columns through the board on [0:n-1].
 * <p>
 * Let: y <- horizontal rows through the board on [0:n-1].
 * @param x number of necessary columns traversed from x=0 -> x=n-1 in order to land vertically in line with a square/tile.
 * @param y number of necessary rows traversed from y=0 -> y=n-1 in order to land horizontally in line with a square/tile.
 */
public record Coord(int x, int y) { }
