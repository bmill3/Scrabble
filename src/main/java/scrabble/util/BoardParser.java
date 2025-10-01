package scrabble.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Parses a console-provided board description into a 2D structure of
 * 2-character tokens per cell (e.g., premium encodings like "2." or ".3").
 * <p>
 * Expected input format from {@link InputScanner}:
 * <ol>
 *   <li>First non-empty line: a positive integer N (board dimension).</li>
 *   <li>Next N lines: each line encodes a row of the board as repeating
 *       groups of <em>two significant characters</em> followed by a single
 *       separator character (any char), i.e., <strong>take two, skip one</strong>.
 *       For example: {@code "ABxCDyEF..."} → row tokens = ["AB", "CD", "EF", ...].</li>
 * </ol>
 * After parsing, {@link #getAllRowsHavePairedStringElements()} exposes the board as
 * a list of String arrays, one array per row, each of length N, each element length 2.
 *
 * <p><strong>Example</strong> (N=3):<br>
 * Input row: {@code "2..3.x.."} → tokens: ["2.", ".3", ".."] </p>
 */
public class BoardParser {

    /** Console input source (shared singleton around System.in). */
    private final InputScanner in;

    /** Raw lines as read: index 0 is the size line; 1..N are the N board rows. */
    private List<String> rawBoardConfig;

    /** Board dimension N (square board: N × N). */
    private int gridDimension;

    /**
     * Parsed board rows. Each element is one row array of length N, where each cell is a
     * 2-character token (e.g., "2.", ".3"). Order is top-to-bottom.
     */
    private final List<String[]> allRowsHavePairedStringElements = new ArrayList<>();

    /**
     * Constructs a parser bound to the provided input scanner.
     *
     * @param in console input provider; must not be {@code null}
     */
    public BoardParser(InputScanner in) {
        this.in = in;
    }

    public BoardParser() { this.in = InputScanner.getInstance(); }

    /**
     * Returns an unmodifiable view of the parsed board rows.
     * <p>
     * Each list element corresponds to a board row (top to bottom).
     * Each row is a {@code String[N]} where every entry is exactly 2 characters.
     *
     * @return immutable view over the parsed rows; empty until {@link #setInitialBoardConfig()}
     *         and {@link #setAllRowsHavePairedStringElements()} have been called successfully
     */
    public List<String[]> getAllRowsHavePairedStringElements() {
        return Collections.unmodifiableList(this.allRowsHavePairedStringElements);
    }

    /**
     * (1)
     * Reads the board configuration from the console:
     * <ul>
     *   <li>Consumes lines until it finds a non-empty size line.</li>
     *   <li>Parses the size as {@code gridDimension} (N).</li>
     *   <li>Reads exactly N additional lines as the raw board rows.</li>
     * </ul>
     *
     * @throws IllegalArgumentException if no size line is available, size is not an integer,
     *                                  or fewer than N board rows are provided
     */
    public void setInitialBoardConfig() {
        rawBoardConfig = new ArrayList<>();
        String sizeLine;

        // Find first non-empty size line
        do {
            if (!in.hasNextLine()) {
                throw new IllegalArgumentException("No size line");
            }
            sizeLine = in.nextLine();
        } while (sizeLine.trim().isEmpty());

        // Store and parse grid dimension
        rawBoardConfig.add(sizeLine);
        try {
            gridDimension = Integer.parseInt(sizeLine.trim());
        } catch (NumberFormatException nfe) {
            throw new IllegalArgumentException("Size line must be an integer, got: \"" + sizeLine + "\"");
        }

        // Read exactly N board rows
        for (int r = 0; r < gridDimension; r++) {
            if (!in.hasNextLine()) {
                throw new IllegalArgumentException("Expected " + gridDimension + " board rows, got " + r);
            }
            rawBoardConfig.add(in.nextLine());
        }
    }

    public void setInitialBoardConfig(String path) {
        rawBoardConfig = new ArrayList<>();
        try {
            rawBoardConfig = Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8);
            gridDimension = Integer.parseInt(rawBoardConfig.getFirst());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Tokenizes each raw board row into an array of {@code gridDimension} 2-character tokens
     * using the {@code take two, skip one} rule, and stores the rows in
     * {@link #allRowsHavePairedStringElements}.
     * <p>
     * Precondition: {@link #setInitialBoardConfig()} must have run successfully.
     *
     * @throws IllegalStateException if called before the initial config is set
     * @throws IllegalArgumentException if any row does not yield exactly {@code gridDimension} tokens
     */
    public void setAllRowsHavePairedStringElements() {
        if (rawBoardConfig == null || rawBoardConfig.size() != gridDimension + 1) {
            throw new IllegalStateException("Initial board config not set or incomplete");
        }

        allRowsHavePairedStringElements.clear();

        // rawBoardConfig[0] is the size line; rows are 1..N
        for (int r = 1; r <= gridDimension; r++) {
            String rawRow = rawBoardConfig.get(r);
            List<String> tokens = splitRowIntoPairs(rawRow);

            if (tokens.size() != gridDimension) {
                throw new IllegalArgumentException(
                        "Row " + (r - 1) + " produced " + tokens.size() +
                                " tokens; expected " + gridDimension + ". Raw: \"" + rawRow + "\""
                );
            }

            allRowsHavePairedStringElements.add(tokens.toArray(new String[0]));
        }
    }

    /**
     * Splits the input into 2-character chunks while skipping every 3rd character.
     * <p>
     * Pattern: indices {@code 0-1} → token, skip index {@code 2}; indices {@code 3-4} → token,
     * skip index {@code 5}; and so on.
     * <p>
     * Example: {@code "ABxCDyEF"} ⇒ {@code ["AB", "CD", "EF"]} (skips 'x' and 'col').
     *
     * @param row input line; if {@code null}, returns an empty list
     * @return list of 2-character tokens extracted by the take-two/skip-one rule
     */
    private List<String> splitRowIntoPairs(String row) {
        List<String> out = new ArrayList<>();
        if (row == null) return out;

        // Take two, skip one: 0-1, skip 2; 3-4, skip 5; ...
        for (int i = 0; i + 1 < row.length(); i += 3) {
            out.add(row.substring(i, i + 2)); // exactly two characters
        }
        return out;
    }
}
