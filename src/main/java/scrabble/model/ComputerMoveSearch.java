package scrabble.model;

import scrabble.model.dto.Coord;
import scrabble.util.GridFactory;
import scrabble.util.TileSet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates ACROSS moves for the current board and rack, then calls the sink with scored results.
 * This is a compact baseline that:
 *  - computes cross-checks,
 *  - uses anchors (L/R adjacency; center on first move),
 *  - extends right, interleaving fixed board letters with rack tiles,
 *  - scores with Scorer immediately at terminals.
 *
 * You can later drop in the full CMU LeftPart + ExtendRight with the same signature.
 */
public final class ComputerMoveSearch {

    private ComputerMoveSearch() {}

    /** Callback for found moves. */
    public interface Sink {
        void accept(String word, List<Coord> placed, TileGrid after, int score);
    }

    private static List<String[]> transposeTokens(List<String[]> src) {
        int n = src.size();
        List<String[]> out = new ArrayList<>(n);
        for (int r = 0; r < n; r++) out.add(new String[n]);
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++)
                out.get(c)[r] = src.get(r)[c];
        return out;
    }

    private static TileGrid transposeGrid(TileGrid g) {
        int n = g.getDimension();
        TileGrid t = new TileGrid(n);
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++) {
                var tile = g.getTile(r, c);
                if (tile != null) t.setTile(c, r, tile);
            }
        return t;
    }

    private static List<scrabble.model.dto.Coord> transposeCoords(List<scrabble.model.dto.Coord> in) {
        List<scrabble.model.dto.Coord> out = new ArrayList<>(in.size());
        for (var p : in) out.add(new scrabble.model.dto.Coord(p.col(), p.row()));
        return out;
    }

    public static void generateDown(List<String[]> tokensOriginal,
                                    Dictionary dict,
                                    String rackLetters,
                                    Sink sink) throws IOException {
        List<String[]> T = transposeTokens(tokensOriginal);
        Sink unwrap = (word, placed, afterT, score) -> {
            TileGrid after = transposeGrid(afterT);
            List<Coord> placedBack = transposeCoords(placed);
            sink.accept(word, placedBack, after, score);
        };
        generateAcross(T, dict, rackLetters, unwrap);
    }


    public static void generateAcross(
            List<String[]> tokensOriginal,
            Dictionary dict,
            String rackLetters,
            Sink sink
    ) throws IOException {

        // Build grids and helpers
        final TileGrid A = GridFactory.buildTiles(tokensOriginal);
        final PremiumGrid P = GridFactory.buildPremiums(A.getDimension());
        final TileSet tiles = TileSet.fromFile();
        final Trie trie = dict.asTrie(tiles);
        final int n = A.getDimension();

        // First-move center anchor handling
        final boolean firstMove = boardEmpty(A);
        final boolean[][] anchors = CrossChecks.anchorsForRow(A);
        if (firstMove) {
            for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) anchors[r][c] = false;
            int[] ctr = centerOf(n);
            anchors[ctr[0]][ctr[1]] = true;
        }

        // valid cross checks
        final int[][] xcheck = CrossChecks.buildForAcross(A, trie);

        // For each anchor in each row, try to extend right
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (!anchors[r][c] || A.hasLetter(r, c)) continue;

                // Cursor starts at trie root; consume fixed prefix to the left (if any)
                Trie.Cursor cur = trie.root();
                int left = c - 1;
                while (left >= 0 && A.hasLetter(r, left)) left--;
                for (int j = left + 1; j < c; j++) {
                    cur = cur.next(A.getLetter(r, j));
                    if (cur == null) break;
                }
                if (cur == null) continue;

                Rack rack = new Rack(rackLetters);
                List<Coord> placed = new ArrayList<>(8);
                extendRight(A, P, xcheck, dict, trie, rack, r, c, cur, placed, sink);
            }
        }
    }

    private static void extendRight(
            TileGrid A,
            PremiumGrid P,
            int[][] xcheck,
            Dictionary dict,
            Trie trie,
            Rack rack,
            int r, int c,
            Trie.Cursor cur,
            List<Coord> placed,
            Sink sink
    ) {
        int n = A.getDimension();

        // Emit on every prefix that is a word (you'll still explore longer words)
        if (cur.isWord()) {
            tryEmit(A, P, trie, dict, placed, sink);
        }

        if (c >= n) return;

        if (A.hasLetter(r, c)) {
            Trie.Cursor nxt = cur.next(A.getLetter(r, c));
            if (nxt != null) extendRight(A, P, xcheck, dict, trie, rack, r, c + 1, nxt, placed, sink);
            return;
        }

        // empty square: must pass vertical cross-check
        int mask = xcheck[r][c];
        if (mask == 0) return;

        // try concrete letters from children that pass cross-check and are in rack
        for (char ch : cur.letters()) {
            int bit = 1 << (ch - 'a');
            if ((mask & bit) == 0) continue;
            if (!rack.takeLetter(ch)) continue;

            Trie.Cursor nxt = cur.next(ch);
            if (nxt != null) {
                A.setTile(r, c, ch, 0, false);       // points don't matter; Scorer uses Trie; blank flag false
                placed.add(new Coord(r, c));
                extendRight(A, P, xcheck, dict, trie, rack, r, c + 1, nxt, placed, sink);
                placed.remove(placed.size() - 1);    // <-- ArrayList-safe
                A.setTile(r, c, (scrabble.model.dto.Tile) null);
            }
            rack.putBackLetter(ch);
        }

        // try blank as any allowed letter
        if (rack.blanks() > 0) {
            for (char ch : cur.letters()) {
                int bit = 1 << (ch - 'a');
                if ((mask & bit) == 0) continue;
                if (!rack.takeBlank()) continue;

                Trie.Cursor nxt = cur.next(ch);
                if (nxt != null) {
                    A.setTile(r, c, ch, 0, true);    // mark tile as blank (0 points)
                    placed.add(new Coord(r, c));
                    extendRight(A, P, xcheck, dict, trie, rack, r, c + 1, nxt, placed, sink);
                    placed.remove(placed.size() - 1);  // <-- fix
                    A.setTile(r, c, (scrabble.model.dto.Tile) null);
                }
                rack.putBackBlank();
            }
        }
    }


    private static void tryEmit(
            TileGrid afterLike,
            PremiumGrid premiums,
            Trie trie,
            Dictionary dict,
            List<Coord> placed,
            Sink sink
    ) {
        try {
            // Build BEFORE by removing placed tiles
            int n = afterLike.getDimension();
            TileGrid before = new TileGrid(n);
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                var t = afterLike.getTile(i, j);
                if (t == null) continue;
                boolean isNew = false;
                for (Coord p : placed) if (p.row() == i && p.col() == j) { isNew = true; break; }
                if (!isNew) before.setTile(i, j, t);
            }

            // Score
            BoardScan scan = new BoardScan(before, afterLike);
            var res = Scorer.score(scan, before, afterLike, premiums, trie, dict);
            String primary = scan.primaryWordForDelta(scan.collectDeltaCoords());
            if (primary.length() < 2) return; // ignore single-letter "words"
            sink.accept(primary, List.copyOf(placed), cloneGrid(afterLike), res.value() == null ? 0 : res.value());
        } catch (Exception ignored) { }
    }

    private static boolean boardEmpty(TileGrid g) {
        int n = g.getDimension();
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (g.hasLetter(r,c)) return false;
        return true;
    }

    private static int[] centerOf(int N) {
        return switch (N) {
            case 7 -> new int[]{3,3};
            case 15 -> new int[]{7,7};
            case 21 -> new int[]{10,10};
            default -> new int[]{N/2, N/2};
        };
    }

    private static TileGrid cloneGrid(TileGrid src) {
        int n = src.getDimension();
        TileGrid dst = new TileGrid(n);
        for (int r=0;r<n;r++) for (int c=0;c<n;c++) {
            var t = src.getTile(r,c);
            if (t != null) dst.setTile(r,c,t);
        }
        return dst;
    }
}
