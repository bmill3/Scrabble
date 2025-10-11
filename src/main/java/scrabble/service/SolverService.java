package scrabble.service;

import scrabble.model.*;
import scrabble.viewmodel.common.ScoreReportViewModel;
import scrabble.util.BoardFormat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class SolverService {
    private SolverService() {}

    public record SolveResult(List<String[]> resultBoardTokens, ScoreReportViewModel report, String word) {}

    public static SolveResult solveBestMove(List<String[]> original, String rack, Dictionary dictionary) throws IOException {
        final class Best { int score = Integer.MIN_VALUE; TileGrid after = null; String placement = null; String word = null; }
        Best best = new Best();

        // gen across
        ComputerMoveSearch.generateAcross(original, dictionary, rack, (word, placed, after, score) -> {
            if (score > best.score && word.length() >= 2) {
                best.score = score;
                best.after = after;
                best.placement = buildPlacementLine(original, after);
                best.word = word;
            }
        });

        // gen down
        ComputerMoveSearch.generateDown(original, dictionary, rack, (word, placed, after, score) -> {
            if (score > best.score && word.length() >= 2) {
                best.score = score;
                best.after = after;
                best.placement = buildPlacementLine(original, after);
                best.word = word;
            }
        });

        if (best.after == null) {
            return new SolveResult(
                    original,
                    new ScoreReportViewModel(null, true, null, false, null),
                    null
            );
        }

        List<String[]> tokens = toTokens(best.after, original);
        return new SolveResult(
                tokens,
                new ScoreReportViewModel(null, false, best.placement, true, best.score),
                best.word
        );
    }

    private static List<String[]> toTokens(TileGrid g, List<String[]> original) {
        int n = g.getDimension();
        List<String[]> out = new ArrayList<>(n);
        for (int r=0;r<n;r++) {
            String[] row = new String[n];
            for (int c=0;c<n;c++) {
                var t = g.getTile(r,c);
                row[c] = (t==null) ? original.get(r)[c] : (" " + t.letter());
            }
            out.add(row);
        }
        return out;
    }

    private static String buildPlacementLine(List<String[]> first, TileGrid after) {
        StringBuilder sb = new StringBuilder("play is ");
        boolean firstItem = true;
        int n = after.getDimension();
        for (int r=0;r<n;r++) for (int c=0;c<n;c++) {
            boolean was = BoardFormat.isLetterToken(first.get(r)[c]);
            boolean is  = after.hasLetter(r,c);
            if (!was && is) {
                if (!firstItem) sb.append(", ");
                sb.append(after.getLetter(r,c)).append(" at (").append(r).append(", ").append(c).append(")");
                firstItem = false;
            }
        }
        return sb.toString();
    }
}
