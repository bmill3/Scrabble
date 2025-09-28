package scrabble.model;

import scrabble.model.dto.Coord;

import java.util.ArrayList;
import java.util.List;

/**
 * Goal: Add pure helper to return the delta cells in order and with their orientation.
 * */
public final class MoveValidator {
    private MoveValidator() { }

    public record Result(boolean isValid, String msg) { }

    public static Result validate(LettersGrid original, LettersGrid result, Dictionary dictionary) {
        boolean isValid;
        boolean emptyPlay;
        String placementLine;
        boolean legal;

        if (secondBoardHasAtLeastTwoNewTilesPlaced(original, result)
                && hasTilePlacedOnCenterStar(result)
                && tilesPlacedCreatedNewValidWord(original, result, dictionary)
        ) {
            return new Result(true, null);
        }
        return new Result(false, "stubbed Result, still need to implement!");
    }

    // 1)
    public static boolean secondBoardHasAtLeastTwoNewTilesPlaced(LettersGrid original, LettersGrid result) {
        int count = 0;
        for (int r = 0; r < result.N; r++) {
            for (int c = 0; c < result.N; c++) {
                if (original.grid[r][c] != result.grid[r][c]) {
                    count++;
                    if (count == 2) return true;
                }
            }
        }
        return false;
    }

    // 2)
    private static boolean hasTilePlacedOnCenterStar(LettersGrid grid) {
        int[] coord =  centerOfBoardCoordinates(grid);
        int x = coord[0];
        int y = coord[1];
        return grid.has(x, y);
    }

    // 3)
    public static boolean tilesPlacedCreatedNewValidWord(LettersGrid original, LettersGrid result, Dictionary dictionary) {
        // 1) get coordinates of new tiles between original and result
        List<Coord> originalPlacedTiles = getTilesOnGrid(original);
        List<Coord> resultPlacedTiles = getTilesOnGrid(result);

        // 2) get a list of coordinates where teh new tiles were seen (delta between original and result)
        List<Coord> newPlacedTiles = getCoordsForNewTilesOnGrid(originalPlacedTiles, resultPlacedTiles);

        // 3) compose the chars at the coordinates into a string
        String newProposedWord = combineCoordsRendersProposedWord(newPlacedTiles, result);

        // 4) see if the composed string is within the dictionary.
        return dictionary.containsWord(newProposedWord);
    }

    public static String combineCoordsRendersProposedWord(List<Coord> newPlacedTiles, LettersGrid result) {
        Coord first = newPlacedTiles.getFirst();
        Coord second = newPlacedTiles.get(1);
        int row1 = first.row();
        int row2 = second.row();
        int col1 = first.col();
        int col2 = second.col();

        // loop invariant termination cases
        int lastColumn = newPlacedTiles.getLast().col();
        int lastRow = newPlacedTiles.getLast().row();

        StringBuilder sb = new StringBuilder();

        // reads top to bottom
        if ((row2 > row1) && (col1 == col2)) {
            for (int r = row1; r < newPlacedTiles.size(); r++) {
                sb.append(result.grid[r][col1]); // col1 or col2, doesn't matter here. within this if statement, both are equivalent and should always be equivalent.
            }
        }

        // reads left to right
        if ((col2 > col1) && (row1 == row2)) {
            for (int c = col1; c <= lastColumn; c++) {
                sb.append(result.grid[row1][c]);
            }

        }
        return sb.toString();
    }

    public static List<Coord> getTilesOnGrid(LettersGrid g) {
        List<Coord> tilesOnBoard = new ArrayList<>();
        for (int r = 0; r < g.N; r++) {
            for (int c = 0; c < g.N; c++) {
                if (g.grid[r][c] != 0) {
                    tilesOnBoard.add(new Coord(r, c));
                }
            }
        }
        return tilesOnBoard;
    }

    /** Note: should always return a list of coordinates.size() >= 2, otherwise the resulting board should be invalid. */
    public static List<Coord> getCoordsForNewTilesOnGrid(List<Coord> originalTiles, List<Coord> resultTiles) {
        List<Coord> newTilesOnGrid = new ArrayList<>();
        // assumes that resultTiles.size() will always be larger than originalTiles.size()
        for (Coord resultTile : resultTiles) {
            if (!originalTiles.contains(resultTile)) {
                newTilesOnGrid.add(resultTile);
            }
        }
        return newTilesOnGrid;
    }

    private static int[] centerOfBoardCoordinates(LettersGrid grid) {
        int [] coordinates = new int [2];
        switch (grid.N) {
            case 7 -> {
                coordinates[0] = 3;
                coordinates[1] = 3;
            }
            case 15 -> {
                coordinates[0] = 7;
                coordinates[1] = 7;
            }
            case 21 -> {
                coordinates[0] = 10;
                coordinates[1] = 10;
            }
            default -> throw new IllegalStateException("Unexpected value: " + grid.N);
        }
        return coordinates;
    }

}

