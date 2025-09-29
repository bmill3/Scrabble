package scrabble.viewmodel.scorechecker;

import scrabble.model.Dictionary;
import scrabble.service.ScoreCheckerService;
import scrabble.viewmodel.common.ScoreReportViewModel;
import java.util.List;

public record ScoreCheckerViewModel(Dictionary dictionary) {

    public ScoreReportViewModel evaluate(List<String[]> original, List<String[]> result) {
        return ScoreCheckerService.evaluate(original, result, dictionary);
    }
}
