package scrabble.model;

import scrabble.model.dto.Orientation;

/**
 * Validates Scrabble moves by combining low-level facts from {@link BoardScan}
 * with game rules and dictionary checks.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Verify shape rules: at least one tile, in a single line, contiguous.</li>
 *   <li>Handle first move vs. subsequent moves (center coverage / adjacency).</li>
 *   <li>Extract the primary word and all cross words formed by the placement.</li>
 *   <li>Check all words against the dictionary.</li>
 *   <li>Return a {@link ValidationResult} describing success or failure with reason text.</li>
 * </ul>
 *
 * <p>MoveValidator itself is stateless and purely functional: all
 * methods are static and operate only on their inputs.
 */
public final class MoveValidator {
    private static final String ILLEGAL_PLAY_MESSAGE = "play is not legal";
    private MoveValidator() { }

    /**
     * A verdict returned by {@link MoveValidator#validate}.
     *
     * @param isValid true if the move is legal according to Scrabble rules
     * @param reason  explanation for invalid moves (null when {@code isValid} is true)
     */
    public record ValidationResult(boolean isValid, String reason) { }

    /**
     * Validates a proposed board state transition from {@code original} to {@code result}.
     *
     * @param original   board before the move
     * @param result     board after the move
     * @param dictionary word dictionary to check validity against
     * @return a {@link ValidationResult} describing whether the move is valid, and if not, why
     */
    public static ValidationResult validate(TileGrid original, TileGrid result, Dictionary dictionary) {
        BoardScan scan = new BoardScan(original, result);
        var delta = scan.collectDeltaCoords();

        // 1) must place at least one tile
        if (delta.isEmpty()) {
            return new ValidationResult(false, ILLEGAL_PLAY_MESSAGE);
        }

        // 2) tiles must be in a single row or a single column (or SINGLE for one tile)
        Orientation o = scan.orientationOf(delta);
        if (o == Orientation.INVALID) {
            return new ValidationResult(false, ILLEGAL_PLAY_MESSAGE);
        }

        // 3) span must be contiguous on the result board (no holes)
        if (!scan.isContiguousOnResult(delta)) {
            return new ValidationResult(false, ILLEGAL_PLAY_MESSAGE);
        }

        // 4) first move vs subsequent moves
        boolean firstMove = !boardContainsAtLeastOneTile(original);
        if (firstMove) {
            // first move: center must be covered AND at least 2 tiles placed
            if (!hasTilePlacedOnCenterStar(result)) {
                return new ValidationResult(false, ILLEGAL_PLAY_MESSAGE);
            }
            if (delta.size() < 2) {
                return new ValidationResult(false, ILLEGAL_PLAY_MESSAGE);
            }
        } else {
            // subsequent move: must connect to existing tiles
            if (!scan.touchesExisting(delta)) {
                return new ValidationResult(false, ILLEGAL_PLAY_MESSAGE);
            }
        }

        // 5) dictionary checks
        String primary = scan.primaryWordForDelta(delta);
        if (primary.length() < 2) {
            return new ValidationResult(false, ILLEGAL_PLAY_MESSAGE);
        }
        if (!dictionary.containsWord(primary)) {
            return new ValidationResult(false, ILLEGAL_PLAY_MESSAGE);
        }

        for (String w : scan.crossWordsForDelta(delta)) {
            if (!dictionary.containsWord(w)) {
                return new ValidationResult(false, ILLEGAL_PLAY_MESSAGE);
            }
        }

        // all checks passed
        return new ValidationResult(true, null);
    }

    // ---------------------------------------------------------------------
    // Private helpers
    // ---------------------------------------------------------------------

    /**
     * Returns true if the original board has one or more tiles placed anywhere.
     *
     * @param original the pre-move board
     * @return true if at least one non-empty cell exists
     */
    private static boolean boardContainsAtLeastOneTile(TileGrid original) {
        for (int r = 0; r < original.getDimension(); r++) {
            for (int c = 0; c < original.getDimension(); c++) {
                if (original.hasLetter(r, c)) return true;
            }
        }
        return false;
    }

    /**
     * Returns true if the result board has a tile placed on the center star.
     *
     * @param grid the board after the move
     * @return true if the center square is occupied
     */
    private static boolean hasTilePlacedOnCenterStar(TileGrid grid) {
        int[] coord =  centerOfBoardCoordinates(grid);
        int x = coord[0];
        int y = coord[1];
        return grid.hasLetter(x, y);
    }

    /**
     * Computes the center square for supported board sizes.
     *
     * @param grid the board whose size determines the center
     * @return {row, col} of the center square
     * @throws IllegalStateException if board size is unexpected
     */
    private static int[] centerOfBoardCoordinates(TileGrid grid) {
        int [] coordinates = new int [2];
        switch (grid.getDimension()) {
            case 7 -> { coordinates[0] = 3; coordinates[1] = 3; }
            case 15 -> { coordinates[0] = 7; coordinates[1] = 7; }
            case 21 -> { coordinates[0] = 10; coordinates[1] = 10; }
            default -> throw new IllegalStateException("Unexpected value: " + grid.getDimension());
        }
        return coordinates;
    }
}
