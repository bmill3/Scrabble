package scrabble.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Letter points & counts loaded at runtime from a file. */
public final class TileSet {

    /** Per-letter info (e.g., 'E' -> (1 pt, 12 tiles)). */
    private final Map<Character, TileInfo> byLetter;
    /** Total tiles across all letters. */
    private final int totalTiles;

    /** Immutable value for one letter row. */
    public record TileInfo(int points, int count) { }

    private TileSet(Map<Character, TileInfo> byLetter) {
        this.byLetter = Collections.unmodifiableMap(byLetter);
        this.totalTiles = byLetter.values().stream().mapToInt(TileInfo::count).sum();
    }

    /** Factory: load from a file with lines like: "* 0 2", "e 1 12", "q 10 1". */
    public static TileSet fromFile() throws IOException {
        String SCRABBLE_TILES_PATH = "dictionaries_and_examples/scrabble_tiles.txt";
        Map<Character, TileInfo> m = new HashMap<>();

        for (String raw : Files.readAllLines(Path.of(SCRABBLE_TILES_PATH), StandardCharsets.UTF_8)) {
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) continue; // allow blanks/comments

            String[] parts = line.split("\\s+");
            if (parts.length != 3) throw new IOException("Bad tileset line: " + line);

            char ch = parts[0].charAt(0);
            ch = (ch == '*') ? '*' : Character.toUpperCase(ch);

            int points = Integer.parseInt(parts[1]);
            int count  = Integer.parseInt(parts[2]);

            m.put(ch, new TileInfo(points, count));
        }

        TileInfo blank = m.get('*');
        if (blank == null || blank.points != 0)
            throw new IOException("Tileset must include \"* 0 <count>\" for blanks.");

        return new TileSet(m);
    }

    public int pointOf(char c) {
        TileInfo ti = byLetter.getOrDefault(norm(c), new TileInfo(0, 0));
        return ti.points();
    }

    public int countOf(char c) {
        TileInfo ti = byLetter.getOrDefault(norm(c), new TileInfo(0, 0));
        return ti.count();
    }

    public Optional<TileInfo> infoOf(char c) {
        return Optional.ofNullable(byLetter.get(norm(c)));
    }

    public Set<Character> letters() { return byLetter.keySet(); }

    public int totalTiles() { return totalTiles; }

    public Map<Character, TileInfo> view() { return byLetter; } // read-only view

    private static char norm(char c) {
        return (c == '*') ? '*' : Character.toUpperCase(c);
    }
}

