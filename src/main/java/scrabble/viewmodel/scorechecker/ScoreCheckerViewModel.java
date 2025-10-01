package scrabble.viewmodel.scorechecker;

import scrabble.model.Dictionary;
import scrabble.service.ScoreCheckerService;
import scrabble.viewmodel.common.ScoreReportViewModel;

import java.io.IOException;
import java.util.List;

public record ScoreCheckerViewModel(Dictionary dictionary) {

    public ScoreReportViewModel evaluate(List<String[]> original, List<String[]> result) {
        try {
            return ScoreCheckerService.evaluate(original, result, dictionary);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
