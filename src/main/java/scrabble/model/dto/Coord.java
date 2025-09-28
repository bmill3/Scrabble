package scrabble.model.dto;

/**
 * Contains the row and col coordinates for any tile (a char within a square) on a board.
 *
 * @param row specified row in the board.
 * @param col specified column in the board.
 */
public record Coord(int row, int col) { }
