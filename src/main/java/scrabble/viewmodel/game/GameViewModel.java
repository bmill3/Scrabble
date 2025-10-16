package scrabble.viewmodel.game;

import javafx.beans.property.*;
import scrabble.service.ActionResult;
import scrabble.service.GuiGameService;

import java.util.ArrayList;
import java.util.List;

/**
 * Root ViewModel connecting GUI to the GuiGameService.
 * Now exposes ActionResult for Play/Pass and listener hooks for GUI refresh.
 */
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

    private final List<Runnable> listeners = new ArrayList<>();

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
        p0.set(s[0]);
        p1.set(s[1]);
        bag.set(svc.bagCount());
        cur.set(svc.currentPlayer());
        first.set(svc.isFirstMove());
        boardVM.refresh();
        rackVM.refresh();
        status.set("");
        fireChanged();
    }

    // ---------- Actions ----------
    public ActionResult play() {
        ActionResult r = svc.play();
        refreshAll();
        setStatus(r);
        return r;
    }

    public ActionResult pass() {
        ActionResult r = svc.pass();
        refreshAll();
        setStatus(r);
        return r;
    }

    public ActionResult exchange(List<Integer> idx) {
        ActionResult r = svc.exchange(idx);
        refreshAll();
        setStatus(r);
        return r;
    }

    public void recall() {
        svc.recallAll();
        boardVM.refresh();
        rackVM.refresh();
        status.set("Recalled.");
        fireChanged();
    }

    public void shuffle() {
        svc.shuffleRack();
        rackVM.refresh();
        fireChanged();
    }

    // ---------- Listeners ----------
    public void addListener(Runnable r) { listeners.add(r); }
    private void fireChanged() { listeners.forEach(Runnable::run); }

    private void setStatus(ActionResult r) { status.set(r.message()); }

    // ---------- Getters ----------
    public BoardViewModel boardVM() { return boardVM; }
    public RackViewModel rackVM() { return rackVM; }
    public ReadOnlyIntegerProperty p0Score() { return p0; }
    public ReadOnlyIntegerProperty p1Score() { return p1; }
    public ReadOnlyIntegerProperty bagCount() { return bag; }
    public ReadOnlyIntegerProperty currentPlayer() { return cur; }
    public ReadOnlyBooleanProperty firstMove() { return first; }
    public ReadOnlyStringProperty status() { return status; }
    public boolean gameOver() { return svc.isGameOver(); }
    public String gameOverText() { return svc.gameOverSummary(); }
}
