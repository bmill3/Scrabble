package scrabble.viewmodel.game;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import scrabble.model.dto.Tile;
import scrabble.service.ActionResult;
import scrabble.service.GuiGameService;

import java.util.List;

public final class GameViewModel {
    private final GuiGameService svc;
    private final IntegerProperty cur = new SimpleIntegerProperty(0);
    private final IntegerProperty p0 = new SimpleIntegerProperty(0);
    private final IntegerProperty p1 = new SimpleIntegerProperty(0);
    private final IntegerProperty bag = new SimpleIntegerProperty(100);
    private final BooleanProperty first = new SimpleBooleanProperty(true);
    private final StringProperty status = new SimpleStringProperty("");

    private final BoardViewModel boardVM;
    private final RackViewModel rackVM;

    public GameViewModel(GuiGameService svc) {
        this.svc = svc;
        this.boardVM = new BoardViewModel(svc);
        this.rackVM = new RackViewModel(svc);
    }

    public void newGame(String dictPath) {
        svc.newGame(dictPath);
        refreshAll();
    }

    public void refreshAll() {
        int[] s = svc.scores();
        p0.set(s[0]); p1.set(s[1]);
        bag.set(svc.bagCount());
        cur.set(svc.currentPlayer());
        first.set(svc.isFirstMove());
        boardVM.refresh();
        rackVM.refresh();
    }

    public void play() { setStatus(svc.play()); refreshAll(); }
    public void pass() { setStatus(svc.pass()); refreshAll(); }
    public void exchange(List<Integer> idx) { setStatus(svc.exchange(idx)); refreshAll(); }
    public void recall() { svc.recallAll(); boardVM.refresh(); rackVM.refresh(); status.set("Recalled."); }
    public void shuffle() { svc.shuffleRack(); rackVM.refresh(); }

    private void setStatus(ActionResult r){ status.set(r.message()); }

    public BoardViewModel boardVM(){ return boardVM; }
    public RackViewModel rackVM(){ return rackVM; }
    public ReadOnlyIntegerProperty p0Score(){ return p0; }
    public ReadOnlyIntegerProperty p1Score(){ return p1; }
    public ReadOnlyIntegerProperty bagCount(){ return bag; }
    public ReadOnlyIntegerProperty currentPlayer(){ return cur; }
    public ReadOnlyBooleanProperty firstMove(){ return first; }
    public ReadOnlyStringProperty status(){ return status; }
}