package scrabble;

import scrabble.model.Board;
import scrabble.model.Dictionary;
import scrabble.util.BoardParser;
import scrabble.util.InputScanner;

public class ScoreCheckerMain {
    public static void main(String[] args) {
        String filePath = args[0];

        Dictionary dictionary = new Dictionary(filePath);
        dictionary.setWords();

        Board b = new Board(new BoardParser(InputScanner.getInstance()));
        System.out.println(b);
    }
}
