package scrabble.service;

import scrabble.model.Compatibility;
import scrabble.model.Dictionary;
import scrabble.util.GridFactory;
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
    public static ScoreReportViewModel evaluate(
            List<String[]> original,
            List<String[]> result,
            Dictionary dictionary
    )
    {
        // 1) compatibility
        Compatibility.Result cmp = Compatibility.check(original, result);
        if (!cmp.compatible()) {
            return new ScoreReportViewModel(
                    cmp.message(),
                    false,
                    null,
                    false,
                    null);
        }

        // grids will be needed for legality/score next; built now for parity
        var lettersA = GridFactory.buildLetters(original);
        var lettersB = GridFactory.buildLetters(result);
        var premiumsA = GridFactory.buildPremiumsFromOriginal(original);


        // 2) delta / placement line
        if (!Compatibility.hasDelta(original, result)) {
            return new ScoreReportViewModel(
                    null,
                    true,
                    null,
                    false,
                    null);
        }
        String placement = Compatibility.buildPlacementLine(original, result);

        // 3) TODO: legality (stubbed false until implemented)
        boolean legal = false;

        // 4) TODO: score (stubbed null until legal)
        Integer score = null;

        return new ScoreReportViewModel(null, false, placement, legal, score);
    }
}
