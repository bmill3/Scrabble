package scrabble;

import scrabble.model.Dictionary;
import scrabble.util.InputScanner;
import scrabble.view.console.ConsoleSolverView;
import scrabble.viewmodel.scorechecker.ScoreCheckerViewModel;

public final class SolverMain {
    public static void main(String[] args) {
        String filePath = "dictionaries_and_examples/" + args[0];
        Dictionary dictionary = new Dictionary(filePath);
        dictionary.setWords();

        var scoreVM = new ScoreCheckerViewModel(dictionary);
        var view = new ConsoleSolverView(InputScanner.getInstance(), scoreVM);
        view.run();
    }
}
