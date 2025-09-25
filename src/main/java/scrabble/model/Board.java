package scrabble.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Board {
    private static final Scanner in = new Scanner(System.in);
    private int n;
    private List<String> originalBoard;
    private Square[][] cells;

    // (1) read raw board from Standard I/O into List<String> originalBoard
    public void readOriginalBoard() {
        originalBoard = new ArrayList<>();
        String sizeLine;

        do {
            if (!in.hasNextLine())
                throw new IllegalArgumentException("No size line");
            sizeLine = in.nextLine();
        } while (sizeLine.trim().isEmpty());

        originalBoard.add(sizeLine);
        n = Integer.parseInt(sizeLine.trim());

        // read the next n rows
        for (int r = 0; r < n; r++) {
            if (!in.hasNextLine())
                throw new IllegalArgumentException("Expected " + n + " board rows, got " + r);
            originalBoard.add(in.nextLine());
        }
    }

    /**
     * Initializes the logical board grid from the raw lines previously read into {@code originalBoard}.
     * <p>
     * Expected input format:
     * <ul>
     *   <li>Line 0: an integer {@code n} (board dimension).</li>
     *   <li>Next {@code n} lines: each line contains exactly {@code n} tokens, separated by single spaces.</li>
     *   <li>Each token is exactly two characters: left = word multiplier ('.','2','3'),
     *       right = letter multiplier ('.','2','3').</li>
     * </ul>
     * Behavior:
     * <ul>
     *   <li>Parses {@code n} from the first line and allocates {@code cells = new Square[n][n]}.</li>
     *   <li>For each row, splits on single space and converts each 2-char token into a {@link Square}
     *       via {@code new Square(l, r)}.</li>
     *   <li>Populates {@code cells} with the parsed squares.</li>
     * </ul>
     * Preconditions:
     * <ul>
     *   <li>{@code originalBoard} has been populated (e.g., by {@code readOriginalBoard()}) and is not empty.</li>
     *   <li>The input strictly follows the format above; malformed rows/tokens will cause exceptions.</li>
     * </ul>
     * Postconditions:
     * <ul>
     *   <li>{@code n} is set and {@code cells} contains the parsed board.</li>
     * </ul>
     * Exceptions:
     * <ul>
     *   <li>{@link IllegalStateException} if {@code originalBoard} is empty.</li>
     *   <li>{@link NumberFormatException} if the first line is not an integer.</li>
     *   <li>{@link IllegalArgumentException} if any token is not exactly two characters or contains
     *       invalid multiplier chars.</li>
     * </ul>
     */
    public void initializeLogicGrid() {
        // i) ensure og board isn't empty
        if (originalBoard.isEmpty()) {
            throw new IllegalStateException("No Input Stored: call getOriginalBoard() first.");
        }

        // ii) set grid dimensions; n is assigned in `readOriginalBoard` *Note*: (assumption: grid is always square)
        cells = new Square[n][n];

//        // iii) start off at the first x
//        for (int i = 1; i <= originalBoard.size(); i++) {
//            String[] row = originalBoard.get(i).split(" ");
//
//            // each String in row[] should ONLY contain a PAIR of two chars
//            for (int j = 0; j < row.length; j++) {
//
//                char l =  row[j].charAt(0);
//                char r = row[j].charAt(1);
//
//                Square s = new Square(l, r);
//                cells[j][i -1] = s;
//            }
//        }

        for (int r = 0; r < n; r++) {
            String row = originalBoard.get(r + 1).trim();
            String[] toks = row.split(" ");
            if (toks.length != n)
                throw new IllegalArgumentException("Row " + r + " has " + toks.length + " tokens; expected " + n);

            for (int c = 0; c < n; c++) {
                String t = toks[c];
                if (t.length() != 2)
                    throw new IllegalArgumentException("Bad token '" + t + "' at (" + r + "," + c + ")");
                cells[r][c] = new Square(t.charAt(0), t.charAt(1));
            }
        }
    }
}
