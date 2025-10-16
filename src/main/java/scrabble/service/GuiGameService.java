package scrabble.service;

import scrabble.model.dto.ValidationResult;
import scrabble.model.dto.Tile;

import java.util.List;

public interface GuiGameService {
    void newGame(String dictionaryPath);
    char[][] boardLetters();                 // '.' for empty (permanent + tentative composed)
    List<Tile> rack();                       // current player's rack (use '_' for blank)
    boolean placeTentative(int row, int col, Tile tile, Character blankAs);
    void removeTentative(int row, int col);
    void recallAll();
    ValidationResult preview();              // score + words + reason
    ActionResult play();                     // commit if valid
    ActionResult pass();
    ActionResult exchange(List<Integer> rackIndexes);
    void shuffleRack();
    int[] scores();                          // [p0, p1]
    int bagCount();
    int currentPlayer();                     // 0 or 1
    boolean isFirstMove();
    String premiumAt(int row, int col);
}