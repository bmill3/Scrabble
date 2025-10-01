package scrabble.util;

import java.util.regex.Pattern;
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
    private static final Pattern WS = Pattern.compile("\\s+");

    private static boolean isLetter(String s) {
        return s.length() == 1 && Character.isLetter(s.charAt(0));
    }

    private static boolean isPremiumChar(String s) {
        if (s.length() != 1) return false;
        char ch = s.charAt(0);
        return ch == '.' || Character.isDigit(ch);
    }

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

        for (int r = 1; r <= gridDimension; r++) {
            String rawRow = rawBoardConfig.get(r);

            // (A) Try robust whitespace tokenizer → rebuild 2-char cells
            List<String> tokens = tokenizeWhitespaceIntoCells(rawRow, gridDimension);

            // (B) If that fails to yield N cells, try legacy fixed-width format
            if (tokens.size() != gridDimension) {
                tokens = splitRowIntoPairsLegacy(rawRow);
            }

            if (tokens.size() != gridDimension) {
                throw new IllegalArgumentException(
                        "Row " + (r - 1) + " produced " + tokens.size() +
                                " tokens; expected " + gridDimension + ". Raw: \"" + rawRow + "\""
                );
            }

            allRowsHavePairedStringElements.add(tokens.toArray(new String[0]));
        }
    }

    private List<String> tokenizeWhitespaceIntoCells(String row, int N) {
        List<String> out = new ArrayList<>();
        if (row == null) return out;
        String trimmed = row.trim();
        if (trimmed.isEmpty()) return out;

        String[] parts = WS.split(trimmed);
        int i = 0;
        while (i < parts.length && out.size() < N) {
            String p = parts[i];

            if (p.length() == 2) {
                // Already a full cell like "3." or ".3" or ".." or " c"
                out.add(p);
                i++;
                continue;
            }

            if (isLetter(p)) {
                // Single letter → normalize to " x"
                out.add(" " + p);
                i++;
                continue;
            }

            if (isPremiumChar(p)) {
                // Need to pair with next premium char to form a 2-char cell
                if (i + 1 < parts.length && isPremiumChar(parts[i + 1])) {
                    out.add(p + parts[i + 1]);
                    i += 2;
                    continue;
                } else {
                    // Can't form a valid premium token; cut out
                    out.clear();
                    return out;
                }
            }

            // Unknown token shape; bail so legacy parser can try
            out.clear();
            return out;
        }

        // If there are extra pieces, but we've already got N cells, ignore the rest.
        // If we didn't reach N, the caller will fall back to legacy.
        return out;
    }

    /** Legacy: take two chars, skip one (0-1 token, 2 skip; 3-4 token, 5 skip; ...) */
    private List<String> splitRowIntoPairsLegacy(String row) {
        List<String> out = new ArrayList<>();
        if (row == null) return out;
        for (int i = 0; i + 1 < row.length(); i += 3) {
            out.add(row.substring(i, i + 2)); // exactly two characters
        }
        return out;
    }
}
