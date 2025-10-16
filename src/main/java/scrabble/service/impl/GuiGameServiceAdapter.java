// src/main/java/scrabble/service/impl/GuiGameServiceAdapter.java
package scrabble.service.impl;

import scrabble.model.PremiumGrid;
import scrabble.model.WordMultiplier;
import scrabble.model.LetterMultiplier;
import scrabble.util.GridFactory;
import scrabble.model.dto.Coord;
import scrabble.model.dto.Tile;
import scrabble.model.dto.ValidationResult;
import scrabble.service.ActionResult;
import scrabble.service.GuiGameService;

import java.util.*;

/**
 * GUI-facing adapter for MVP GUI.
 * Uses GridFactory for premiums and mock gameplay data.
 */
public final class GuiGameServiceAdapter implements GuiGameService {

    private static final int N = 15;

    // Permanent board
    private final char[][] board = new char[N][N];

    // Tentative buffer for current turn
    private record Tentative(Tile tile, Character blankAs) { }
    private final Map<Coord, Tentative> tentative = new HashMap<>();

    // Player racks
    @SuppressWarnings("unchecked")
    private final List<Tile>[] racks = new List[]{new ArrayList<>(), new ArrayList<>()};

    // Game state
    private final int[] scores = new int[]{0, 0};
    private int cur = 0;
    private boolean firstMove = true;
    private int passes = 0;
    private int bagCount = 100;
    private final Random rng = new Random();

    // Premiums
    private PremiumGrid premiums = GridFactory.buildPremiums(N);

    @Override
    public void newGame(String dictionaryPath) {
        for (int r = 0; r < N; r++) Arrays.fill(board[r], '.');

        tentative.clear();
        scores[0] = scores[1] = 0;
        cur = 0;
        firstMove = true;
        passes = 0;
        bagCount = 100;

        racks[0].clear();
        racks[1].clear();
        for (int i = 0; i < 7; i++) {
            racks[0].add(draw());
            racks[1].add(draw());
        }

        // build board premiums from dictionaries_and_examples
        premiums = GridFactory.buildPremiums(N);
    }

    // ---------- Read APIs ----------
    @Override public char[][] boardLetters() {
        char[][] out = copy(board);
        for (var e : tentative.entrySet()) {
            Coord c = e.getKey();
            Tentative t = e.getValue();
            char base = t.tile().letter();
            char show = (base == '_' && t.blankAs != null)
                    ? Character.toUpperCase(t.blankAs)
                    : Character.toUpperCase(base);
            out[c.row()][c.col()] = show;
        }
        return out;
    }

    @Override public List<Tile> rack() { return List.copyOf(racks[cur]); }
    @Override public int[] scores() { return new int[]{scores[0], scores[1]}; }
    @Override public int bagCount() { return bagCount; }
    @Override public int currentPlayer() { return cur; }
    @Override public boolean isFirstMove() { return firstMove; }

    // ---------- Tentative placement ----------
    @Override
    public boolean placeTentative(int row, int col, Tile tile, Character blankAs) {
        if (!inBounds(row, col)) return false;
        if (board[row][col] != '.') return false;
        tentative.put(new Coord(row, col), new Tentative(tile, blankAs));
        return true;
    }

    @Override public void removeTentative(int row, int col) { tentative.remove(new Coord(row, col)); }
    @Override public void recallAll() { tentative.clear(); }

    // ---------- Preview ----------
    @Override
    public ValidationResult preview() {
        if (tentative.isEmpty())
            return new ValidationResult(false, "Place at least one tile.", 0);

        boolean sameRow = tentative.keySet().stream().map(Coord::row).distinct().count() == 1;
        boolean sameCol = tentative.keySet().stream().map(Coord::col).distinct().count() == 1;
        if (!sameRow && !sameCol)
            return new ValidationResult(false, "Must be one row or one column.", 0);

        if (firstMove && tentative.keySet().stream().noneMatch(c -> c.row() == 7 && c.col() == 7))
            return new ValidationResult(false, "First move must cover center.", 0);

        int previewScore = tentative.size(); // stub
        return new ValidationResult(true, null, previewScore);
    }

    // ---------- Actions ----------
    @Override
    public ActionResult play() {
        ValidationResult vr = preview();
        if (!vr.ok()) return new ActionResult(false, vr.reason());

        for (var e : tentative.entrySet()) {
            Coord c = e.getKey();
            Tentative t = e.getValue();
            char base = t.tile().letter();
            char placed = (base == '_' && t.blankAs != null)
                    ? Character.toUpperCase(t.blankAs)
                    : Character.toUpperCase(base);
            board[c.row()][c.col()] = placed;
            removeFromRack(cur, base);
        }
        tentative.clear();

        int gained = Math.max(1, vr.pendingScore());
        scores[cur] += gained;
        refill(cur);

        firstMove = false;
        passes = 0;
        cur ^= 1;

        return new ActionResult(true, "Played for " + gained + " points.");
    }

    @Override
    public ActionResult pass() {
        tentative.clear();
        passes++;
        cur ^= 1;
        return new ActionResult(true, "Passed.");
    }

    @Override
    public ActionResult exchange(List<Integer> rackIndexes) {
        if (rackIndexes == null || rackIndexes.isEmpty())
            return new ActionResult(false, "Select tiles to exchange.");
        if (bagCount < rackIndexes.size())
            return new ActionResult(false, "Not enough tiles in bag.");

        var idx = new TreeSet<Integer>(Comparator.reverseOrder());
        idx.addAll(rackIndexes);

        int exchanged = 0;
        for (int i : idx) {
            if (i < 0 || i >= racks[cur].size()) continue;
            racks[cur].remove(i);
            exchanged++;
        }
        for (int k = 0; k < exchanged; k++) racks[cur].add(draw());
        return new ActionResult(true, "Exchanged " + exchanged + " tile(s).");
    }

    @Override public void shuffleRack() { Collections.shuffle(racks[cur]); }

    // ---------- Premium Lookup ----------
    @Override
    public String premiumAt(int row, int col) {
        if (premiums == null) premiums = GridFactory.buildPremiums(N);
        var w = premiums.word(row, col);
        if (w != null && w != WordMultiplier.NONE) {
            return switch (w) { case DOUBLE -> "DW"; case TRIPLE -> "TW"; case QUADRUPLE -> "4W"; default -> ""; };
        }
        var l = premiums.letter(row, col);
        if (l != null && l != LetterMultiplier.NONE) {
            return switch (l) { case DOUBLE -> "DL"; case TRIPLE -> "TL"; case QUADRUPLE -> "4L"; default -> ""; };
        }
        return "";
    }

    // ---------- Helpers ----------
    private static boolean inBounds(int r, int c) { return 0 <= r && r < N && 0 <= c && c < N; }

    private static char[][] copy(char[][] src) {
        char[][] out = new char[N][N];
        for (int r = 0; r < N; r++) System.arraycopy(src[r], 0, out[r], 0, N);
        return out;
    }

    private void refill(int player) {
        while (racks[player].size() < 7 && bagCount > 0)
            racks[player].add(draw());
    }

    private Tile draw() {
        if (bagCount > 0) bagCount--;
        char ch = (char) ('A' + rng.nextInt(26));
        return new Tile(ch, letterPoints(ch), false);
    }

    private int letterPoints(char ch) {
        ch = Character.toUpperCase(ch);
        return switch (ch) {
            case 'Q','Z' -> 10;
            case 'J','X' -> 8;
            case 'K' -> 5;
            case 'F','H','V','W','Y' -> 4;
            case 'B','C','M','P' -> 3;
            case 'D','G' -> 2;
            default -> 1;
        };
    }

    private void removeFromRack(int player, char letterUsed) {
        for (int i = 0; i < racks[player].size(); i++) {
            if (Character.toUpperCase(racks[player].get(i).letter()) ==
                    Character.toUpperCase(letterUsed)) {
                racks[player].remove(i);
                return;
            }
        }
        for (int i = 0; i < racks[player].size(); i++) {
            if (racks[player].get(i).letter() == '_') {
                racks[player].remove(i);
                return;
            }
        }
    }
}
