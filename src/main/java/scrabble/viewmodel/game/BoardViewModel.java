package scrabble.viewmodel.game;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import scrabble.model.dto.Tile;
import scrabble.service.GuiGameService;

public final class BoardViewModel {
    private final GuiGameService svc;
    private final StringProperty[][] cells = new StringProperty[15][15];

    public BoardViewModel(GuiGameService svc) {
        this.svc = svc;
        for (int r=0;r<15;r++)
            for (int c=0;c<15;c++)
                cells[r][c] = new SimpleStringProperty("");
    }

    public void refresh() {
        char[][] g = svc.boardLetters();
        for (int r=0;r<15;r++)
            for (int c=0;c<15;c++)
                cells[r][c].set(g[r][c]=='.' ? "" : String.valueOf(g[r][c]));
    }

    public StringProperty cell(int r, int c){ return cells[r][c]; }

    public boolean drop(int r, int c, Tile tile, Character blankAs) {
        boolean ok = svc.placeTentative(r, c, tile, blankAs);
        if (ok) refresh();
        return ok;
    }

    public void remove(int r, int c) {
        svc.removeTentative(r,c); refresh();
    }

    public String premiumAt(int row, int col) {
        return svc.premiumAt(row, col);
    }
}