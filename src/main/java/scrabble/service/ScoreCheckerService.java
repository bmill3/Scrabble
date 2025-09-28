package scrabble.service;

import scrabble.model.*;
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
        LettersGrid lettersA = GridFactory.buildLetters(original);
        LettersGrid lettersB = GridFactory.buildLetters(result);
        PremiumGrid premiumsA = GridFactory.buildPremiumsFromOriginal(original);

        // 2) delta / placement line
        if (!Compatibility.hasDelta(original, result)) {
            return new ScoreReportViewModel(
                    null,
                    true,
                    null,
                    false,
                    null);
        }

        String placementLine = Compatibility.buildPlacementLine(original, result);
        MoveValidator.Result moveValidatorResult =  MoveValidator.validate(lettersA, lettersB, dictionary);

        // 3) legal move
        if (!moveValidatorResult.isValid()) {
            return new ScoreReportViewModel(
                    moveValidatorResult.msg(),
                    false,
                    placementLine,
                    false,
                    null
            );
        }

        return new ScoreReportViewModel(null, false, "stub", true, 100000000);
//        // TODO: legality (stubbed false until implemented)
//        boolean legal = moveValidatorResult.isValid();
//
//        // 4) TODO: score (stubbed null until legal)
//        Integer score = null;
//
//        return new ScoreReportViewModel(null, false, placementLine, legal, score);
    }
}
