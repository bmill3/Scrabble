package scrabble.service;

import scrabble.model.*;
import scrabble.util.GridFactory;
import scrabble.util.TileSet;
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

        // 2) grids
        TileGrid lettersA = GridFactory.buildTiles(original);
        TileGrid lettersB = GridFactory.buildTiles(result);
        PremiumGrid premiumsA = GridFactory.buildPremiums(original.size()); // create a clean premium grid regardless of the placed tiles.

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
        var tiles = TileSet.fromFile();             // points source for trie
        Trie trie = dictionary.asTrie(tiles);       // build trie from loaded words
        var score = Scorer.score(scan, lettersA, lettersB, premiumsA, trie, dictionary);

        return new ScoreReportViewModel(null, false, placementLine, true, score.value());
    }
}
