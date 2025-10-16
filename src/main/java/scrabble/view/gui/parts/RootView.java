package scrabble.view.gui.parts;

import javafx.scene.layout.BorderPane;
import scrabble.viewmodel.game.GameViewModel;

public final class RootView extends BorderPane {
    public RootView(GameViewModel vm) {
        var board = new BoardView(vm.boardVM());
        board.getStyleClass().add("board");

        var rack  = new RackView(vm.rackVM(), vm);

        var controls = new ControlsView(vm);
        controls.getStyleClass().add("controls");

        setCenter(board);
        setBottom(rack);
        setRight(controls);
    }
}
