// src/main/java/scrabble/model/Scorer.java
package scrabble.model;

import scrabble.model.dto.Coord;
import scrabble.model.dto.Orientation;

import java.util.*;

public final class Scorer {
    private final BoardScan scan;
    private final TileGrid before;
    private final TileGrid after;
    private final PremiumGrid premiums;
    private final Trie trie;      // <-- use trie for letter values
    private final Dictionary dict;

    private Scorer(
            BoardScan scan,
            TileGrid before,
            TileGrid after,
            PremiumGrid premiums,
            Trie trie,
            Dictionary dict
    ) {
        this.scan = scan;
        this.before = before;
        this.after = after;
        this.premiums = premiums;
        this.trie = trie;
        this.dict = dict;
    }

    public record ScoreResult(Integer value) { }

    public static ScoreResult score(
            BoardScan scan,
            TileGrid before,
            TileGrid after,
            PremiumGrid premiums,
            Trie trie,           // <-- pass trie in
            Dictionary dict
    ) {
        return new Scorer(scan, before, after, premiums, trie, dict).score();
    }

    private ScoreResult score() {
        List<Coord> delta = scan.collectDeltaCoords();
        if (delta.isEmpty()) return new ScoreResult(0);

        // PRIMARY word string + coords in reading order
        Orientation o = scan.orientationOf(delta);
        List<Coord> primaryCoords = primaryWordCoords(o, delta);
        if (primaryCoords.isEmpty()) return new ScoreResult(0);

        String primary = readWord(primaryCoords);
        int[] primaryPts = trie.letterPointsOf(primary);
        if (primaryPts == null) return new ScoreResult(0); // should not happen if validated

        int total = 0;
        total += scorePrimary(primaryCoords, primaryPts, delta);

        // Cross words
        Orientation cross = (o == Orientation.HORIZONTAL || o == Orientation.SINGLE)
                ? Orientation.VERTICAL : Orientation.HORIZONTAL;

        for (Coord placed : delta) {
            List<Coord> crossCoords = wordCoordsThrough(placed, cross);
            if (crossCoords.size() > 1) {
                String crossWord = readWord(crossCoords);
                int[] crossPts = trie.letterPointsOf(crossWord);
                if (crossPts != null) {
                    total += scoreCross(crossCoords, crossPts, placed);
                }
            }
        }

        // Bingo
        if (delta.size() == 7) total += 50;

        return new ScoreResult(total);
    }

    /* ---------- helpers ---------- */

    private String readWord(List<Coord> coords) {
        StringBuilder sb = new StringBuilder(coords.size());
        for (Coord c : coords) sb.append(after.getLetter(c.row(), c.col()));
        return sb.toString();
    }

    private List<Coord> primaryWordCoords(Orientation o, List<Coord> delta) {
        if (o == Orientation.INVALID) return List.of();
        if (o == Orientation.SINGLE) {
            Coord p = delta.getFirst();
            String h = scan.wordPassingThrough(p.row(), p.col(), 0, 1);
            String v = scan.wordPassingThrough(p.row(), p.col(), 1, 0);
            Orientation eff = (h.length() >= v.length()) ? Orientation.HORIZONTAL : Orientation.VERTICAL;
            return wordCoordsThrough(p, eff);
        }
        return wordCoordsThrough(delta.getFirst(), o);
    }

    private List<Coord> wordCoordsThrough(Coord seed, Orientation o) {
        int dr = (o == Orientation.VERTICAL) ? 1 : 0;
        int dc = (o == Orientation.HORIZONTAL) ? 1 : 0;

        // rewind to head
        Coord head = scan.rewindToHead(seed.row(), seed.col(), dr, dc);

        // read forward coords
        List<Coord> coords = new ArrayList<>();
        int r = head.row();
        int c = head.col();
        while (scan.resultHasLetter(r, c)) {
            coords.add(new Coord(r, c));
            r += dr; c += dc;
        }
        return coords;
    }

    /** Primary: letter & word multipliers apply on NEW tiles only. */
    private int scorePrimary(List<Coord> coords, int[] pts, List<Coord> delta) {
        Set<Coord> placed = new HashSet<>(delta);
        int wordMul = 1;
        int sum = 0;

        for (int i = 0; i < coords.size(); i++) {
            Coord c = coords.get(i);
            int base = pts[i];

            // blanks always score 0
            var tile = after.getTile(c.row(), c.col());
            if (tile != null && tile.blank()) base = 0;

            int letterMul = 1;
            if (placed.contains(c)) {
                letterMul = premiumLetterAt(c);
                wordMul *= premiumWordAt(c);
            }
            sum += base * letterMul;
        }
        return sum * wordMul;
    }

    /** Cross: apply only the placed tile’s premiums to that word. */
    private int scoreCross(List<Coord> coords, int[] pts, Coord placed) {
        int sum = 0;
        int wordMul = premiumWordAt(placed);

        for (int i = 0; i < coords.size(); i++) {
            Coord c = coords.get(i);
            int base = pts[i];

            var tile = after.getTile(c.row(), c.col());
            if (tile != null && tile.blank()) base = 0;

            int letterMul = c.equals(placed) ? premiumLetterAt(placed) : 1;
            sum += base * letterMul;
        }
        return sum * wordMul;
    }

    private int premiumLetterAt(Coord c) {
        return premiums.letter(c.row(), c.col()).x;
    }

    private int premiumWordAt(Coord c) {
        return premiums.word(c.row(), c.col()).x;
    }
}
