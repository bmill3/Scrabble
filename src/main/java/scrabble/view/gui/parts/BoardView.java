package scrabble.view.gui.parts;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import scrabble.model.dto.Tile;
import scrabble.view.gui.widgets.TileNode;
import scrabble.viewmodel.game.BoardViewModel;

public final class BoardView extends GridPane {
    private final BoardViewModel vm;

    public BoardView(BoardViewModel vm) {
        this.vm = vm;
        setHgap(2); setVgap(2);
        for (int r=0;r<15;r++) for (int c=0;c<15;c++) add(makeCell(r,c), c, r);
        vm.refresh();
    }

    private StackPane makeCell(int r, int c){
        Label l = new Label(); l.textProperty().bind(vm.cell(r,c));
        StackPane cell = new StackPane(l);
        cell.setMinSize(38,38); cell.setPrefSize(38,38); cell.setAlignment(Pos.CENTER);
        cell.getStyleClass().add("cell");

        cell.setOnDragOver(e -> { if (e.getDragboard().hasString()) { e.acceptTransferModes(TransferMode.MOVE); } e.consume(); });

        cell.setOnDragDropped(e -> {
            var db = e.getDragboard();
            boolean ok = false;
            if (db.hasString()) {
                String s = db.getString();        // "A" or "_" (blank; ask later)
                Character blankAs = null;
                char ch = s.charAt(0);
                if (ch == '_') {
                    // Minimal inline prompt (code-only)
                    String input = new javafx.scene.control.TextInputDialog().showAndWait().orElse("");
                    if (!input.isEmpty()) blankAs = Character.toUpperCase(input.charAt(0));
                }
                ok = vm.drop(r, c, new Tile(ch, 0), blankAs); // score unused in GUI
            }
            e.setDropCompleted(ok);
            e.consume();
        });

        return cell;
    }
}