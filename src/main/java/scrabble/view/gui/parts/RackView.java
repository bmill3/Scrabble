// src/main/java/scrabble/view/gui/parts/RackView.java
package scrabble.view.gui.parts;

import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import scrabble.model.dto.Tile;
import scrabble.view.gui.widgets.TileNode;
import scrabble.viewmodel.game.GameViewModel;
import scrabble.viewmodel.game.RackViewModel;

import java.util.HashSet;
import java.util.Set;

public final class RackView extends HBox {
    private final Set<Integer> hidden = new HashSet<>();

    public RackView(RackViewModel rackVM, GameViewModel gameVM) {
        setId("rackView");
        setSpacing(6); setPadding(new Insets(8));
        rackVM.tiles().addListener((ListChangeListener<? super Tile>) ch -> { hidden.clear(); rebuild(rackVM); });
        rebuild(rackVM);
        setFocusTraversable(true); requestFocus();
        setOnKeyPressed(e -> { switch (e.getCode()) {
            case ENTER -> gameVM.play(); case R -> gameVM.recall();
            case S -> gameVM.shuffle(); case P -> gameVM.pass();
            default -> {} }});
    }

    private void rebuild(RackViewModel rackVM) {
        getChildren().clear();
        var tiles = rackVM.tiles();
        for (int i = 0; i < tiles.size(); i++) {
            Tile t = tiles.get(i);
            TileNode node = new TileNode(t.letter());
            final int idx = i;

            node.setOnDragDetected(e -> {
                var db = node.startDragAndDrop(TransferMode.MOVE);
                var cc = new ClipboardContent();
                cc.putString(t.letter() + ":" + idx);          // <-- ensure index is included
                db.setContent(cc);
                db.setDragView(node.snapshot(new SnapshotParameters(), null));
                node.getStyleClass().add("dragging"); node.setOpacity(0.35);
                e.consume();
            });

            node.setOnDragDone(e -> {
                boolean success = e.isDropCompleted();
                if (success) {
                    hidden.add(idx);
                    getChildren().remove(node);                 // <-- remove from HBox
                } else {
                    node.getStyleClass().remove("dragging");
                    node.setOpacity(1.0);
                }
                e.consume();
            });

            if (hidden.contains(i)) {
                node.setManaged(false);
                node.setVisible(false);
            }
            getChildren().add(node);
        }
    }
}