package scrabble.service.impl;

import scrabble.model.dto.*;
import scrabble.service.ActionResult;
import scrabble.service.GuiGameService;

import java.util.ArrayList;
import java.util.List;

/** Bridges GUI → your existing GameService/Board/Validator/Scorer. */
public final class GuiGameServiceAdapter implements GuiGameService {
    // TODO: real fields to your Board/TileGrid/Bag/Rack/Rules/Dictionary/etc.
    // private final GameServiceImplementation game; ...

    public GuiGameServiceAdapter() {
        // TODO: wire real dependencies here or via DI
    }

    @Override public void newGame(String dictionaryPath) {
        // TODO: build Dictionary, Board, Bag, Racks, Rules; reset state
    }

    @Override public char[][] boardLetters() {
        // TODO: compose permanent board + tentative buffer into 15x15
        return new char[15][15];
    }

    @Override public List<Tile> rack() {
        // TODO: return current rack view (Tile records)
        return new ArrayList<>();
    }

    @Override public boolean placeTentative(int row, int col, Tile tile, Character blankAs) {
        // TODO: update a placement buffer; for blanks store blankAs
        return true;
    }

    @Override public void removeTentative(int row, int col) {
        // TODO: remove from placement buffer
    }

    @Override public void recallAll() {
        // TODO: clear placement buffer back to rack
    }

    @Override public ValidationResult preview() {
        // TODO: run MoveValidator + Scorer on buffer; return your dto.ValidationResult
        return new ValidationResult(true, 0, List.of(), null);
    }

    @Override public ActionResult play() {
        // TODO: if preview.valid, commit tiles, refill rack, advance turn
        return new ActionResult(false, "Not implemented");
    }

    @Override public ActionResult pass() {
        // TODO: advance turn; manage pass counters/endgame
        return new ActionResult(true, "Passed.");
    }

    @Override public ActionResult exchange(List<Integer> rackIndexes) {
        // TODO: swap specified tiles with bag (if enough tiles)
        return new ActionResult(false, "Exchange unavailable.");
    }

    @Override public void shuffleRack() {
        // TODO: shuffle current rack order (UX only)
    }

    @Override public int[] scores() {
        // TODO: return [p0, p1]
        return new int[]{0,0};
    }

    @Override public int bagCount() {
        // TODO
        return 100;
    }

    @Override public int currentPlayer() {
        // TODO
        return 0;
    }

    @Override public boolean isFirstMove() {
        // TODO
        return true;
    }
}