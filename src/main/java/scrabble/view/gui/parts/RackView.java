package scrabble.view.gui.parts;

import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import scrabble.model.dto.Tile;
import scrabble.view.gui.widgets.TileNode;
import scrabble.viewmodel.game.GameViewModel;
import scrabble.viewmodel.game.RackViewModel;

public final class RackView extends HBox {
    public RackView(RackViewModel rackVM, GameViewModel gameVM) {
        setSpacing(6); setPadding(new Insets(8));
        rackVM.tiles().addListener((ListChangeListener<? super Tile>) ch -> rebuild(rackVM));
        rebuild(rackVM);
        setFocusTraversable(true); requestFocus(); // keys work immediately
        setOnKeyPressed(e -> { switch (e.getCode()) {
            case ENTER -> gameVM.play(); case R -> gameVM.recall();
            case S -> gameVM.shuffle(); case P -> gameVM.pass();
            default -> {} }});
    }

    private void rebuild(RackViewModel rackVM) {
        getChildren().clear();
        for (var t : rackVM.tiles()) {
            TileNode node = new TileNode(t.letter());
            node.setOnDragDetected(e -> {
                var db = node.startDragAndDrop(TransferMode.MOVE);
                var cc = new ClipboardContent();
                cc.putString(String.valueOf(t.letter())); // '_' for blank
                db.setContent(cc);
                e.consume();
            });
            getChildren().add(node);
        }
    }
}