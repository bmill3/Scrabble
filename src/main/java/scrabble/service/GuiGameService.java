// src/main/java/scrabble/service/GuiGameService.java
package scrabble.service;

import scrabble.model.dto.ValidationResult;
import scrabble.model.dto.Tile;
import java.util.List;

public interface GuiGameService {
    void newGame(String dictionaryPath);
    char[][] boardLetters();
    List<Tile> rack();
    boolean placeTentative(int row, int col, Tile tile, Character blankAs);
    void removeTentative(int row, int col);
    void recallAll();
    ValidationResult preview();
    ActionResult play();
    ActionResult pass();
    ActionResult exchange(List<Integer> rackIndexes);
    void shuffleRack();
    int[] scores();
    int bagCount();
    int currentPlayer();
    boolean isFirstMove();
    String premiumAt(int row, int col);
    boolean isGameOver();
    String gameOverSummary();
}
