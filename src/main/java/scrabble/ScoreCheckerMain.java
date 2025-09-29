package scrabble;

import scrabble.model.Dictionary;
import scrabble.util.InputScanner;
import scrabble.view.console.ConsoleScoreCheckerView;
import scrabble.viewmodel.scorechecker.ScoreCheckerViewModel;

public class ScoreCheckerMain {
    public static void main(String[] args) {
        String filePath = "dictionaries_and_examples/" + args[0];

        Dictionary dictionary = new Dictionary(filePath);
        dictionary.setWords();

        var vm = new ScoreCheckerViewModel(dictionary);
        var view = new ConsoleScoreCheckerView(InputScanner.getInstance(), vm);
        view.run();
    }
}
