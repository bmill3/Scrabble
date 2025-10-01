package scrabble.model;

import scrabble.model.dto.Coord;
import scrabble.model.dto.Orientation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Read-only helper that scans two board snapshots (original and result) to extract facts
 * about a placement. It never mutates inputs and performs no I/O.
 * <p>
 * Capabilities include:
 * <ul>
 *   <li>Detecting the newly placed coordinates (delta) between boards.</li>
 *   <li>Determining placement orientation and contiguity on the result board.</li>
 *   <li>Finding the primary word formed by a placement and all perpendicular cross words.</li>
 *   <li>Low-level directional word reads (rewind-to-head, read-forward).</li>
 *   <li>Checking whether a placement touches any pre-existing tiles on the original board.</li>
 * </ul>
 */
public final class BoardScan {
    private final TileGrid original;
    private final TileGrid result;
    private final int gridSize;

    /**
     * Creates a scanner bound to a specific pair of board snapshots.
     *
     * @param original the board state before the placement
     * @param result   the board state after the placement
     * @throws IllegalArgumentException if board sizes differ
     */
    public BoardScan(TileGrid original, TileGrid result) {
        this.original = original;
        this.result = result;
        if (original.getGridSize() != result.getGridSize()) {
            throw new IllegalArgumentException("Mismatched board sizes");
        } else {
            this.gridSize = result.getGridSize();
        }
    }

    /**
     * Returns the dimension (N) of the square board.
     *
     * @return board size N
     */
    public int size() { return gridSize; }

    // -------------------------
    // Basic Navigation
    // -------------------------

    /**
     * Checks whether (r,c) is a valid in-bounds coordinate for this board.
     *
     * @param r row index
     * @param c column index
     * @return true if 0 ≤ r,c &lt; N
     */
    public boolean inBounds(int r, int c) { return ((r >= 0) && (r < gridSize) && (c >= 0) && (c < gridSize)); }

    /**
     * Tests whether the result board contains a letter at (r,c).
     *
     * @param r row index
     * @param c column index
     * @return true if in-bounds and {@code result.grid[r][c] != 0}
     */
    public boolean resultHasLetter(int r, int c) { return ((inBounds(r, c)) && result.hasLetter(r, c)); }

    /**
     * Tests whether the original board contains a letter at (r,c).
     *
     * @param r row index
     * @param c column index
     * @return true if in-bounds and {@code original.grid[r][c] != 0}
     */
    public boolean originalHasLetter(int r, int c) { return ((inBounds(r, c)) && (original.hasLetter(r, c))); }

    /**
     * Returns the character at (r,c) on the result board.
     * Caller must ensure a letter exists at that location.
     *
     * @param r row index
     * @param c column index
     * @return the letter at (r,c) on the result board
     */
    public char letterAtResult(int r, int c) {
        if (!resultHasLetter(r, c)) throw new IllegalArgumentException("No letter at ("+r+", "+c+")");
        return result.getLetter(r, c);
    }

    // -------------------------
    // Data Helpers
    // -------------------------

    /**
     * Computes the set of coordinates that are empty on the original board
     * and occupied on the result board (i.e., newly placed tiles).
     *
     * @return list of newly occupied coordinates in row-major scan order
     */
    public List<Coord> collectDeltaCoords() {
        List<Coord> delta = new ArrayList<>();
        for (int r = 0; r < gridSize; r++) {
            for (int c = 0; c < gridSize; c++) {
                if (!originalHasLetter(r, c) && resultHasLetter(r, c)) {
                    delta.add(new Coord(r, c));
                }
            }
        }
        return delta;
    }

    /**
     * Determines the placement orientation from a list of newly placed coordinates.
     * <ul>
     *   <li>{@link Orientation#SINGLE} for exactly one new tile.</li>
     *   <li>{@link Orientation#HORIZONTAL} if all rows are equal.</li>
     *   <li>{@link Orientation#VERTICAL} if all columns are equal.</li>
     *   <li>{@link Orientation#INVALID} if empty, L-shaped, or scattered.</li>
     * </ul>
     *
     * @param delta list of newly placed coordinates
     * @return the inferred orientation
     */
    public Orientation orientationOf(List<Coord> delta) {
        if (delta == null || delta.isEmpty()) {
            return Orientation.INVALID;
        }
        boolean sameRow = delta.stream().map(Coord::row).distinct().count() == 1;
        boolean sameCol = delta.stream().map(Coord::col).distinct().count() == 1;

        if (sameRow && sameCol) {
            return Orientation.SINGLE;
        }
        if (sameRow) {
            return Orientation.HORIZONTAL;
        }
        if (sameCol) {
            return Orientation.VERTICAL;
        }
        return Orientation.INVALID;
    }

    /**
     * Verifies that between the min and max coordinates along the inferred line
     * on the <em>result</em> board there are no empty cells (no holes). Existing
     * letters may fill between placed tiles; any zero cell inside the span fails.
     *
     * @param delta list of newly placed coordinates
     * @return true if the span is fully occupied on the result board
     */
    public boolean isContiguousOnResult(List<Coord> delta) {
        Orientation o = orientationOf(delta);
        if (o == Orientation.INVALID) return false;
        if (o == Orientation.SINGLE) return true;       // one tile -> no holes
        if (o == Orientation.HORIZONTAL) {
            int row = delta.getFirst().row();
            int minCol = delta.stream().mapToInt(Coord::col).min().orElseThrow();
            int maxCol = delta.stream().mapToInt(Coord::col).max().orElseThrow();
            for (int c = minCol; c <= maxCol; c++) {
                if (!resultHasLetter(row, c)) return false;
            }
            return true;
        } else {
            int col = delta.getFirst().col();
            var minRow = delta.stream().mapToInt(Coord::row).min().orElseThrow();
            int maxRow = delta.stream().mapToInt(Coord::row).max().orElseThrow();
            for (int r = minRow; r <= maxRow; r++) {
                if (!resultHasLetter(r, col)) return false;
            }
            return true;
        }
    }

    /**
     * Checks whether any newly placed tile is orthogonally adjacent (up/down/left/right)
     * to a pre-existing tile on the original board. Use this to enforce the
     * "must touch an existing word" rule after the first move.
     *
     * @param delta list of newly placed coordinates
     * @return true if at least one new tile touches an original tile
     */
    public boolean touchesExisting(List<Coord> delta) {
        for (Coord p : delta) {
            int r = p.row();
            int c = p.col();
            if (
                    (r > 0 && originalHasLetter(r - 1, c)) ||
                            (r + 1 < gridSize && originalHasLetter(r + 1, c)) ||
                            (c > 0 && originalHasLetter(r, c - 1 )) ||
                            (c + 1 < gridSize && originalHasLetter(r, c + 1))
            ) {
                return true;
            }
        }
        return false;
    }

    // -------------------------
    // Directional word reads
    // -------------------------

    /**
     * Walks backward from (r,c) along direction (dr,dc) until the first cell
     * of the contiguous word on the result board is found, and returns that head.
     * Assumes (r,c) is in-bounds.
     *
     * @param r  starting row
     * @param c  starting column
     * @param dr row step (-1,0,1)
     * @param dc col step (-1,0,1)
     * @return coordinate of the head cell for this word
     */
    public Coord rewindToHead(int r, int c, int dr, int dc) {
        int i = r;
        int j = c;
        while (inBounds(i - dr, j - dc) && resultHasLetter(i - dr, j - dc)) {
            i -= dr;
            j -= dc;
        }
        return new Coord(i, j);
    }

    /**
     * Reads forward from a known head cell along (dr,dc) on the result board,
     * concatenating letters until an empty cell or boundary is reached.
     *
     * @param r  head row
     * @param c  head column
     * @param dr row step
     * @param dc col step
     * @return the word string found from head to tail
     */
    public String readWordFromHead(int r, int c, int dr, int dc) {
        StringBuilder sb = new StringBuilder();
        int i = r;
        int j = c;
        while (inBounds(i, j) && resultHasLetter(i, j)) {
            sb.append(letterAtResult(i, j));
            i += dr;
            j += dc;
        }
        return sb.toString();
    }

    /**
     * Returns the full word that passes through (r,c) along direction (dr,dc).
     * It first rewinds to the true head and then reads forward.
     *
     * @param r  any row on the word
     * @param c  any column on the word
     * @param dr row step
     * @param dc col step
     * @return the full word string through (r,c)
     */
    public String wordPassingThrough(int r, int c, int dr, int dc) {
        Coord head = rewindToHead(r, c, dr, dc);
        return readWordFromHead(head.row(), head.col(), dr, dc);
    }


    // -------------------------
    // Primary and cross words
    // -------------------------

    /**
     * Builds the primary word formed by the placement: extend from the placed
     * line through any pre-existing letters on the result board to return the
     * full contiguous word string. Returns an empty string when orientation is invalid.
     *
     * @param delta list of newly placed coordinates
     * @return the primary word string, or empty string if invalid orientation
     */
    public String primaryWordForDelta(List<Coord> delta) {
        Orientation o = orientationOf(delta);
        if (o ==  Orientation.INVALID) { return ""; }
        if (o == Orientation.SINGLE) {
             Coord p = delta.getFirst();
             String h = wordPassingThrough(p.row(), p.col(), 0, 1);
             String v = wordPassingThrough(p.row(), p.col(), 1, 0);
             // prefer a word that actually formed (length >= 2); tie-breaker = longer
            if (h.length() >= 2 || v.length() >= 2) {
                return (h.length() >= v.length()) ? h: v;
            }
            // neither axis formed a multi-letter word
            return (h.length() == v.length()) ? h : v;
        }
        if (o == Orientation.HORIZONTAL) {
            int row = delta.getFirst().row();
            int minCol = delta.stream().mapToInt(Coord::col).min().orElseThrow();
            Coord head = rewindToHead(row, minCol, 0, 1);
            return readWordFromHead(head.row(), head.col(), 0, 1);
        } else {    // VERTICAL
            int col = delta.getFirst().col();
            int minRow = delta.stream().mapToInt(Coord::row).min().orElseThrow();
            Coord head = rewindToHead(minRow, col, 1, 0);
            return readWordFromHead(head.row(), head.col(), 1, 0);
        }
    }

    /**
     * Returns the perpendicular cross word formed at a newly placed tile, if any.
     * Words of length &lt; 2 are suppressed and returned as an empty string.
     *
     * @param placed  the coordinate of a newly placed tile
     * @param primary the primary orientation of the placement
     * @return the cross word string, or empty string if none
     */
    public String crossWordAt(Coord placed, Orientation primary) {
        if (primary == Orientation.INVALID) return "";
        if (primary == Orientation.HORIZONTAL) {
            String w = wordPassingThrough(placed.row(), placed.col(), 1, 0);
            return (w.length() >= 2) ? w: "";
        } else  {
            String w = wordPassingThrough(placed.row(), placed.col(), 0, 1);
            return (w.length() >= 2) ? w: "";
        }
    }

    /**
     * Collects all perpendicular cross words created by a placement, omitting
     * any single-letter results.
     *
     * @param delta list of newly placed coordinates
     * @return list of cross word strings (length ≥ 2)
     */
    public List<String> crossWordsForDelta(List<Coord> delta) {
        Orientation o = orientationOf(delta);

        // If SINGLE, choose the effective primary by longest axis through the placed tile
        if (o == Orientation.SINGLE) {
            Coord p = delta.getFirst();
            String h = wordPassingThrough(p.row(), p.col(), 0, 1);
            String v = wordPassingThrough(p.row(), p.col(), 1, 0);
            Orientation effective = (h.length() >= v.length()) ? Orientation.HORIZONTAL : Orientation.VERTICAL;

            List<String> out = new ArrayList<>();
            for (Coord q : delta) {
                String w = crossWordAt(q, effective);
                if (!w.isEmpty()) out.add(w);
            }
            return out;
        }

        List<String> out = new ArrayList<>();
        for (Coord p : delta) {
            String w = crossWordAt(p, o);
            if (!w.isEmpty()) out.add(w);
        }
        return out;
    }

    /**
     * Returns a copy of the delta coordinates ordered along their line:
     * left-to-right for horizontal placements, top-to-bottom for vertical placements.
     * If orientation is invalid or single, the returned list will be an empty copy.
     *
     * @param delta list of newly placed coordinates
     * @return ordered copy of delta along the placement axis
     */
    public List<Coord> sortedDeltaLinear(List<Coord> delta) {
        Orientation o = orientationOf(delta);
        if (o == Orientation.INVALID || o == Orientation.SINGLE) return List.of();
        List<Coord> copy = new ArrayList<>(delta);
        if (o == Orientation.HORIZONTAL) copy.sort(Comparator.comparingInt(Coord::col));
        else copy.sort(Comparator.comparingInt(Coord::row));
        return copy;
    }
}
