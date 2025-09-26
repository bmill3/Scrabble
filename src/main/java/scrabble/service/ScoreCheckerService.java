package scrabble.service;

import scrabble.model.Dictionary;
import scrabble.viewmodel.common.ScoreReportViewModel;

import java.util.List;

public final class ScoreCheckerService {

    private ScoreCheckerService() {  }

    /**
     * Core goes here:
     * 1) check compatibility (return incompatibilityLine if not)
     * 2) detect delta & build placementLine (or emptyPlay=true)
     * 3) legality (dictionary, anchors/center, words)
     * 4) scoring (main + crosses)
     * @param original
     * @param result
     * @param dictionary
     * @return
     */
    public static ScoreReportViewModel evaluate(List<String[]> original, List<String[]> result, Dictionary dictionary) {
        // TODO: call pure core functions. For now, a placeholder to keep wiring compiling

        // detect empty play quickly
        boolean anyNew = false;
        int N = original.size();

        outer:
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                String a = original.get(r)[c];
                String b = result.get(r)[c];
                boolean aIsLetter = a.length() == 1 && Character.isLetter(a.charAt(0));
                boolean bIsLetter = b.length() == 1 && Character.isLetter(b.charAt(0));
                if (aIsLetter && bIsLetter) { anyNew = true; break outer; }
            }
        }
        if (!anyNew) {
            return new ScoreReportViewModel(null, true, null, false, null);
        }

        // temporary until real implementation fills these
        String placement = "play is <fill_info>";
        boolean legal = false;
        Integer score = null;
        return new ScoreReportViewModel(null, false, placement, legal, score);
    }
}
