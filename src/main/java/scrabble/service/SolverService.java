package scrabble.service;

import scrabble.model.*;
import scrabble.util.GridFactory;
import scrabble.util.TileSet;
import scrabble.viewmodel.common.ScoreReportViewModel;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static scrabble.util.BoardFormat.isLetterToken;

public final class SolverService {
    private SolverService() {}

    /** Small result DTO the Console view can render. */
    public record SolveResult(
            List<String[]> resultBoardTokens,
            ScoreReportViewModel report
    ) {}

    /**
     * Minimal solver: try placing ONE rack letter at any anchor square (adjacent to an existing tile
     * or the center on the first move). Score with Scorer and pick the best.
     *
     * @param original original board tokens (N rows of 2-char cells)
     * @param rack lowercase letters (e.g., "catdogs"). '*' not yet supported (simple baseline)
     */
    public static SolveResult solveSingleTile(List<String[]> original, String rack, Dictionary dictionary) {
        int N = original.size();
        // Construct a working copy of tokens we can modify for scoring trials
        List<String[]> bestTokens = deepCopy(original);
        int bestScore = Integer.MIN_VALUE;
        String bestPlacementLine = null;
        boolean foundAny = false;

        try {
            TileGrid lettersA = GridFactory.buildTiles(original);
            PremiumGrid premiumsA = GridFactory.buildPremiums(N);
            var tiles = TileSet.fromFile();
            Trie trie = dictionary.asTrie(tiles);

            boolean firstMove = boardEmpty(lettersA);

            // generate anchor squares
            List<int[]> anchors = new ArrayList<>();
            if (firstMove) {
                int[] ctr = centerOf(N);
                anchors.add(new int[]{ctr[0], ctr[1]});
            } else {
                for (int r = 0; r < N; r++) {
                    for (int c = 0; c < N; c++) {
                        if (!lettersA.hasLetter(r, c) && touchesExisting(lettersA, r, c)) {
                            anchors.add(new int[]{r, c});
                        }
                    }
                }
            }

            for (int[] a : anchors) {
                int r = a[0], c = a[1];
                for (char raw : rack.toCharArray()) {
                    char ch = Character.toLowerCase(raw);
                    if (ch < 'a' || ch > 'z') continue; // skip non-letters/blanks in this baseline

                    // Make trial tokens board
                    List<String[]> trial = deepCopy(original);
                    trial.get(r)[c] = " " + ch; // 2-char letter token: (space)(letter)

                    // Build trial grids
                    TileGrid lettersB = GridFactory.buildTiles(trial);

                    // Validate legality
                    MoveValidator.ValidationResult mv = MoveValidator.validate(lettersA, lettersB, dictionary);
                    if (!mv.isValid()) continue;

                    // Score with existing Scorer path
                    BoardScan scan = new BoardScan(lettersA, lettersB);
                    var score = Scorer.score(scan, lettersA, lettersB, premiumsA, trie, dictionary);

                    // Build placement line (token diff)
                    String placementLine = buildPlacementLine(original, trial);

                    int val = (score.value() == null) ? 0 : score.value();
                    if (val > bestScore) {
                        bestScore = val;
                        bestTokens = trial;
                        bestPlacementLine = placementLine;
                        foundAny = true;
                    }
                }
            }

            if (!foundAny) {
                return new SolveResult(
                        original,
                        new ScoreReportViewModel(
                                null,           // incompatibility
                                true,           // empty play (no legal move found)
                                null,           // placement line
                                false,          // legal
                                null            // score
                        )
                );
            }

            return new SolveResult(
                    bestTokens,
                    new ScoreReportViewModel(
                            null,
                            false,
                            bestPlacementLine,
                            true,
                            bestScore
                    )
            );

        } catch (IOException e) {
            // Surface as "incompatible boards" so the console stays consistent
            return new SolveResult(
                    original,
                    new ScoreReportViewModel(
                            "I/O error: " + e.getMessage(),
                            false,
                            null,
                            false,
                            null
                    )
            );
        }
    }

    private static List<String[]> deepCopy(List<String[]> grid) {
        List<String[]> copy = new ArrayList<>(grid.size());
        for (String[] row : grid) copy.add(row.clone());
        return copy;
    }

    private static boolean boardEmpty(TileGrid g) {
        int n = g.getDimension();
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (g.hasLetter(r,c)) return false;
        return true;
    }

    private static boolean touchesExisting(TileGrid g, int r, int c) {
        int n = g.getDimension();
        if (r > 0 && g.hasLetter(r-1,c)) return true;
        if (r+1 < n && g.hasLetter(r+1,c)) return true;
        if (c > 0 && g.hasLetter(r,c-1)) return true;
        return c+1 < n && g.hasLetter(r,c+1);
    }

    private static int[] centerOf(int N) {
        return switch (N) {
            case 7  -> new int[]{3,3};
            case 15 -> new int[]{7,7};
            case 21 -> new int[]{10,10};
            default -> new int[]{N/2, N/2};
        };
    }

    /** Reimplemented here to avoid depending on token-level Compatibility for one-board solve. */
    private static String buildPlacementLine(List<String[]> first, List<String[]> second) {
        StringBuilder sb = new StringBuilder("play is ");
        boolean firstItem = true;
        int N = first.size();
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                String a = first.get(r)[c];
                String b = second.get(r)[c];
                boolean aLet = isLetterToken(a);
                boolean bLet = isLetterToken(b);
                if (!aLet && bLet) {
                    if (!firstItem) sb.append(", ");
                    char ch = Character.toLowerCase(b.charAt(1));
                    sb.append(ch).append(" at (").append(r).append(", ").append(c).append(")");
                    firstItem = false;
                }
            }
        }
        return sb.toString();
    }
}
