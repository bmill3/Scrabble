package scrabble.service;

import scrabble.model.*;
import scrabble.util.GridFactory;
import scrabble.viewmodel.common.ScoreReportViewModel;

import java.io.IOException;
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
    ) throws IOException {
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
        PremiumGrid premiumsA = GridFactory.buildPremiums(original.size()); // create a clean premium grid regardless of the placed tiles.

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
        MoveValidator.ValidationResult mvr =  MoveValidator.validate(lettersA, lettersB, dictionary);

        // 3) legal move
        if (!mvr.isValid()) {
            return new ScoreReportViewModel(
                    mvr.reason(),
                    false,
                    placementLine,
                    false,
                    null
            );
        }

        BoardScan scan = new BoardScan(lettersA, lettersB);
        TileSet tiles = TileSet.fromFile();
        var score = Scorer.score(scan, lettersA, lettersB, premiumsA, tiles, dictionary);

        if (score.value() == null) {
            return new ScoreReportViewModel(null, false, placementLine, false, null);   // FIXME: just a stub
        }

        // if no branch statements execute, ScoreReportViewModel assumes the following:
        return new ScoreReportViewModel(null, false, placementLine, true, -1);

//
//        // 4) TODO: score (stubbed null until legal)
//        Integer score = null;
//
//        return new ScoreReportViewModel(null, false, placementLine, legal, score);
    }
}
