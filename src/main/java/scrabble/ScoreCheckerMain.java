package scrabble;

import scrabble.model.Board;
import scrabble.model.Dictionary;

public class ScoreCheckerMain {
    public static void main(String[] args) {
        String filePath = args[0];

        Dictionary dictionary = new Dictionary(filePath);
        dictionary.setWords();

        Board board = new Board();
        board.readOriginalBoard();
        board.initializeLogicGrid();

    }
}
