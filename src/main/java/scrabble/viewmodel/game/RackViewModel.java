package scrabble.viewmodel.game;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import scrabble.model.dto.Tile;
import scrabble.service.GuiGameService;

public final class RackViewModel {
    private final GuiGameService svc;
    private final ObservableList<Tile> tiles = FXCollections.observableArrayList();

    public RackViewModel(GuiGameService svc) { this.svc = svc; }

    public void refresh() { tiles.setAll(svc.rack()); }

    public ObservableList<Tile> tiles(){ return tiles; }
}