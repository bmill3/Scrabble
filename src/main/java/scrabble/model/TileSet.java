package scrabble.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Immutable letter values & counts (including blanks). */
public final class TileSet {
    /** Per-letter point value, e.g., 'A' -> 1, 'Q' -> 10. */
    private final Map<Character, Integer> points;
    /** Per-letter supply (bag count), e.g., 'E' -> 12, 'Q' -> 1. */
    private final Map<Character, Integer> counts;
    /** Total tiles available across all letters. */
    private final int totalTiles;

    private TileSet(Map<Character, Integer> points, Map<Character, Integer> counts) {
        this.points = Collections.unmodifiableMap(points);
        this.counts = Collections.unmodifiableMap(counts);
        this.totalTiles = counts.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int pointOf(char c) {
        return points.getOrDefault(Character.toUpperCase(c), 0);
    }

    public int countOf(char c) {
        return counts.getOrDefault(Character.toUpperCase(c), 0);
    }

    public int totalTiles() { return totalTiles; }

    public Map<Character, Integer> pointsView() { return points; }
    public Map<Character, Integer> countsView() { return counts; }

    /** Load a tileset from a text file with lines like:  "e 1 12"  or  "* 0 2" for blanks. */
    public static TileSet fromFile() throws IOException {
        Map<Character, Integer> p = new HashMap<>();
        Map<Character, Integer> c = new HashMap<>();

        for (String raw : Files.readAllLines(Path.of("dictionaries_and_examples/scrabble_tiles.txt"), StandardCharsets.UTF_8)) {
            String line = raw.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\s+");
            if (parts.length != 3) {
                throw new IOException("Bad tileset line: \"" + line + "\" (expected: <char> <points> <count>)");
            }
            char ch = parts[0].charAt(0);
            ch = (ch == '*') ? '*' : Character.toUpperCase(ch);            // '*' denotes blank
            int points = Integer.parseInt(parts[1]);
            int count  = Integer.parseInt(parts[2]);

            p.put(ch, points);
            c.put(ch, count);
        }

        return new TileSet(p, c);
    }
}

