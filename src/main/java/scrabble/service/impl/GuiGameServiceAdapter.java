package scrabble.service.impl;

import scrabble.model.*;
import scrabble.model.dto.*;
import scrabble.service.ActionResult;
import scrabble.service.GuiGameService;
import scrabble.util.GridFactory;
import scrabble.util.TileSet;

import java.util.*;

/**
 * GUI-facing adapter for MVP GUI.
 * Validates via MoveValidator and scores via Scorer.
 */
public final class GuiGameServiceAdapter implements GuiGameService {

    private static final int N = 15;
    private static final String DICT_PATH  = "dictionaries_and_examples/sowpods.txt";
    private static final String TILES_PATH = "dictionaries_and_examples/scrabble_tiles.txt";

    // permanent board (null = empty)
    private final TileGrid board = new TileGrid(N);

    // tentative placements this turn
    private record Tentative(Tile tile, Character blankAs) {}
    private final Map<Coord, Tentative> tentative = new HashMap<>();

    // racks / scores / turn
    @SuppressWarnings("unchecked")
    private final List<Tile>[] racks = new List[]{new ArrayList<>(), new ArrayList<>()};
    private final int[] scores = new int[]{0, 0};
    private int cur = 0;
    private boolean firstMove = true;
    private int passes = 0;
    private int bagCount = 100;
    private final Random rng = new Random();

    // model helpers
    private PremiumGrid premiums = GridFactory.buildPremiums(N);
    private final scrabble.model.Dictionary dict = initDictionary();  // ✅ words loaded
    private final Trie trie = initTrie(dict);                         // ✅ trie built from same dict

    private static scrabble.model.Dictionary initDictionary() {
        scrabble.model.Dictionary d = new scrabble.model.Dictionary(DICT_PATH);
        d.setWords(); // load SOWPODS -> lowercase
        return d;
    }
    private static Trie initTrie(scrabble.model.Dictionary d) {
        try {
            return d.asTrie(TileSet.fromFile()); // letter points + words
        } catch (java.io.IOException e) {
            throw new RuntimeException("Failed to load tileset: " + TILES_PATH, e);
        }
    }

    @Override
    public void newGame(String dictionaryPath) {
        // clear board
        for (int r = 0; r < N; r++) for (int c = 0; c < N; c++) board.setTile(r, c, null);
        tentative.clear();

        // reset state
        scores[0] = scores[1] = 0;
        cur = 0; firstMove = true; passes = 0; bagCount = 100;

        // fresh racks
        racks[0].clear(); racks[1].clear();
        for (int i = 0; i < 7; i++) { racks[0].add(draw()); racks[1].add(draw()); }

        premiums = GridFactory.buildPremiums(N);
    }

    // ---------- READ ----------
    @Override
    public char[][] boardLetters() {
        char[][] out = new char[N][N];
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                Tile t = board.getTile(r, c);
                out[r][c] = (t == null) ? '.' : Character.toUpperCase(t.letter());
            }
        }
        // overlay tentative (UI shows uppercase)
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

    // ---------- Tentative ----------
    @Override
    public boolean placeTentative(int row, int col, Tile tile, Character blankAs) {
        if (!inBounds(row, col)) return false;
        if (board.hasLetter(row, col)) return false;
        tentative.put(new Coord(row, col), new Tentative(tile, blankAs));
        return true;
    }
    @Override public void removeTentative(int row, int col) { tentative.remove(new Coord(row, col)); }
    @Override public void recallAll() { tentative.clear(); }

    // ---------- Preview (validate + compute points) ----------
    @Override
    public ValidationResult preview() {
        if (tentative.isEmpty())
            return new ValidationResult(false, "Place at least one tile.", 0);

        // Build AFTER grid: commit tentative as LOWERCASE for model/dictionary
        TileGrid after = new TileGrid(N);
        for (int r = 0; r < N; r++) for (int c = 0; c < N; c++) {
            Tile t = board.getTile(r, c);
            if (t != null) after.setTile(r, c, t);
        }
        for (var e : tentative.entrySet()) {
            Coord c = e.getKey();
            Tentative t = e.getValue();
            char lower = Character.toLowerCase(t.tile().letter());
            after.setTile(c.row(), c.col(), new Tile(lower, t.tile().points(), t.tile().blank()));
        }

        // Validate (dictionary is loaded + lowercase)
        MoveValidator.ValidationResult mv = MoveValidator.validate(board, after, dict);
        if (!mv.isValid()) return new ValidationResult(false, mv.reason(), 0);

        // Score
        BoardScan scan = new BoardScan(board, after);
        Scorer.ScoreResult sr = Scorer.score(scan, board, after, premiums, trie, dict);
        int gained = (sr == null || sr.value() == null) ? 0 : sr.value();
        return new ValidationResult(true, null, gained);
    }

    // ---------- Play ----------
    @Override
    public ActionResult play() {
        ValidationResult vr = preview();
        if (!vr.ok()) return ActionResult.invalid(vr.reason());

        for (var e : tentative.entrySet()) {
            Coord c = e.getKey();
            Tentative t = e.getValue();
            char lower = Character.toLowerCase(t.tile().letter());
            board.setTile(c.row(), c.col(), new Tile(lower, t.tile().points(), t.tile().blank()));
            removeFromRack(cur, t.tile().letter());
        }
        tentative.clear();

        int gained = Math.max(1, vr.pendingScore());
        scores[cur] += gained;
        refill(cur);
        firstMove = false;
        passes = 0;
        cur ^= 1;
        computerTurn();

        return ActionResult.valid("Played for " + gained + " points.", gained);
    }

    @Override
    public ActionResult pass() {
        tentative.clear();
        passes++;
        cur ^= 1;                   // hand turn to computer
        computerTurn();             // computer moves immediately
        return ActionResult.valid("Passed.", 0);
    }

    @Override
    public ActionResult exchange(List<Integer> rackIndexes) {
        if (rackIndexes == null || rackIndexes.isEmpty())
            return ActionResult.invalid("Select tiles to exchange.");
        if (bagCount < rackIndexes.size())
            return ActionResult.invalid("Not enough tiles in bag.");

        var idx = new TreeSet<Integer>(Comparator.reverseOrder());
        idx.addAll(rackIndexes);
        int exchanged = 0;
        for (int i : idx) {
            if (i < 0 || i >= racks[cur].size()) continue;
            racks[cur].remove(i); exchanged++;
        }
        for (int k = 0; k < exchanged; k++) racks[cur].add(draw());
        return ActionResult.valid("Exchanged " + exchanged + " tile(s).", 0);
    }

    @Override public void shuffleRack() { Collections.shuffle(racks[cur]); }

    // ---------- Premiums ----------
    @Override
    public String premiumAt(int row, int col) {
        if (premiums == null) premiums = GridFactory.buildPremiums(N);
        var w = premiums.word(row, col);
        if (w != null && w != WordMultiplier.NONE) {
            return switch (w) { case DOUBLE -> "DW"; case TRIPLE -> "TW"; default -> ""; };
        }
        var l = premiums.letter(row, col);
        if (l != null && l != LetterMultiplier.NONE) {
            return switch (l) { case DOUBLE -> "DL"; case TRIPLE -> "TL"; default -> ""; };
        }
        return "";
    }

    // ---------- Helpers ----------
    private static boolean inBounds(int r, int c) { return 0 <= r && r < N && 0 <= c && c < N; }

    private void refill(int player) {
        while (racks[player].size() < 7 && bagCount > 0) racks[player].add(draw());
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

    private void removeFromRack(int player, char used) {
        for (int i = 0; i < racks[player].size(); i++) {
            if (Character.toUpperCase(racks[player].get(i).letter()) == Character.toUpperCase(used)) {
                racks[player].remove(i); return;
            }
        }
    }

    // ---------- Computer Turn ----------
    private void computerTurn() {
        try {
            // 1. Convert current board to token list for solver
            List<String[]> original = new ArrayList<>();
            for (int r = 0; r < 15; r++) {
                String[] row = new String[15];
                for (int c = 0; c < 15; c++) {
                    var t = board.getTile(r, c);
                    row[c] = (t == null) ? ".." : (" " + t.letter());
                }
                original.add(row);
            }

            // 2. Build rack string
            StringBuilder sb = new StringBuilder();
            for (Tile t : racks[cur]) sb.append(Character.toLowerCase(t.letter()));
            String rackLetters = sb.toString();

            // 3. Ask solver for best move
            var res = scrabble.service.SolverService.solveBestMove(original, rackLetters, dict);
            if (res.word() == null) {
                System.out.println("[Computer] No valid move found.");
                passes++;
                cur ^= 1;
                return;
            }

            // 4. Apply resultBoardTokens -> update model grid
            var tokens = res.resultBoardTokens();
            for (int r = 0; r < 15; r++) {
                for (int c = 0; c < 15; c++) {
                    String tok = tokens.get(r)[c];
                    if (scrabble.util.BoardFormat.isLetterToken(tok)) {
                        char ch = Character.toLowerCase(scrabble.util.BoardFormat.letterOf(tok));
                        board.setTile(r, c, new Tile(ch, letterPoints(ch), false));
                    }
                }
            }

            // 5. Update score
            scores[cur] += res.report().score();
            refill(cur);
            System.out.println("[Computer] Played " + res.word() + " for " + res.report().score() + " points.");

            // 6. Next turn back to player
            cur ^= 1;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
