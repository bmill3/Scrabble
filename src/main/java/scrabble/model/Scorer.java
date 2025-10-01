package scrabble.model;

import scrabble.model.dto.Coord;

import java.util.*;

public final class Scorer {
    private final BoardScan scan;
    private final TileGrid before;
    private final TileGrid after;
    private final PremiumGrid premiums;
    private final TileSet tileSet;
    private final Dictionary dict;

    private Scorer(
            BoardScan scan,
            TileGrid before,
            TileGrid after,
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
    public record ScoreResult(Integer value) { }

    public static ScoreResult score(
            BoardScan scan,
            TileGrid before,
            TileGrid after,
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
        return new ScoreResult(-1);
    }
    //  ----------------------

    private int computeScore(List<Coord> coords) {
        return -1;
    }

    private Map<Coord, List<Direction>> getOrthogonalCoordDirectionsForWord(List<Coord> coordsOfWord) {
        return null;
    }

    private int score(List<Coord> coords, PremiumGrid premiums) {
        return -1;
    }

    private Set<Direction> getSurroundingSquaresForTile(Coord coord) {
        return null;
    }

}
