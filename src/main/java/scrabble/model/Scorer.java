package scrabble.model;

import scrabble.model.dto.Coord;
import scrabble.model.dto.Orientation;

import java.util.*;

public final class Scorer {
    private final BoardScan scan;
    private final LettersGrid before;
    private final LettersGrid after;
    private final PremiumGrid premiums;
    private final TileSet tileSet;
    private final Dictionary dict;

    private Scorer(
            BoardScan scan,
            LettersGrid before,
            LettersGrid after,
            PremiumGrid premiums,
            TileSet tiles,
            Dictionary dict
    ) {
        this.scan = scan;
        this.before = before;
        this.after = after;
        this.premiums = premiums;
        this.tileSet = tiles;
        this.dict = dict;
    }

    // ----- Public API -----
    public static ScoreResult score(
            BoardScan scan,
            LettersGrid before,
            LettersGrid after,
            PremiumGrid premiums,
            TileSet tiles,
            Dictionary dict
    ) {
        return new Scorer(scan, before, after, premiums, tiles, dict).score();
    }

    public enum Direction { LEFT, RIGHT, UP, DOWN }

    // ----- Algorithm -----
    private ScoreResult score() {
        BoardScan scan = new BoardScan(before, after);
        var deltaCoords = scan.collectDeltaCoords();
        computeScore(deltaCoords);
    }
    //  ----------------------

    private int computeScore(List<Coord> coords) {
        Map<Coord, List<Direction>> adjacentTilesAtCoords = getOrthogonalCoordDirectionsForWord(coords);
        Orientation initialOrientation = scan.orientationOf(coords);
        if (adjacentTilesAtCoords.size() == 1) {
            return score(coords, premiums);
        }

        if (adjacentTilesAtCoords.size() > 1) {
            computeScore()
        }
    }

    private Map<Coord, List<Direction>> getOrthogonalCoordDirectionsForWord(List<Coord> coordsOfWord) {
        Map<Coord, List<Direction>> out = new HashMap<>();
        for (Coord coord : coordsOfWord) {
            Set<Direction> adjacentSquaresWithTiles = getSurroundingSquaresForTile(coord);
            List<Direction> adjSquaresListed = new ArrayList<>(adjacentSquaresWithTiles.stream().toList());
            out.put(coord, adjSquaresListed);
        }
        return out;
    }

    private int score(List<Coord> coords, PremiumGrid premiums) {
        int score = 0;
        boolean wordMultiplier;
        boolean tileMultiplier;
        int x = coords.getFirst().row();
        int y = coords.getFirst().col();
        if (!(premiums.L[x][y] == LetterMultiplier.NONE)) {
            wordMultiplier = true;
        }
        // TODO: implement the score method.
    }

    /** Can't return none because that'd be incontiguous, the board has already been validated by the time this method
     * gets called. Therefore, the given coordinate must have at least one neighboring tile.
     * @param coord
     * @return
     */
    private Set<Direction> getSurroundingSquaresForTile(Coord coord) {
        Set<Direction> surroundingSquares = new HashSet<>();
        for (Direction square : Direction.values()) {
            // LEFT
            if (
                    square.equals(Direction.LEFT) &&
                            (
                                    scan.inBounds(coord.row(), coord.col() - 1) &&
                                            after.has(coord.row(), coord.col() - 1)
                            )
            ) {
                surroundingSquares.add(Direction.LEFT);
            }

            // RIGHT
            else if (
                    square.equals(Direction.RIGHT) &&
                            (
                                    scan.inBounds(coord.row(), coord.col() + 1) &&
                                            after.has(coord.row(), coord.col() + 1)
                            )
            ) {
                surroundingSquares.add(Direction.RIGHT);
            }

            // UP
            else if (
                    square.equals(Direction.UP) &&
                            (
                                    scan.inBounds(coord.row() - 1, coord.col()) &&
                                            after.has(coord.row() - 1, coord.col())
                            )
            ) {
                surroundingSquares.add(Direction.UP);
            }

            else {
                surroundingSquares.add(Direction.DOWN);
            }
        }
        return surroundingSquares;
    }


    public record ScoreResult(Integer value) {
    }

}
