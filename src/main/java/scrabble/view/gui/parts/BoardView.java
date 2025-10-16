package scrabble.view.gui.parts;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import scrabble.model.dto.Tile;
import scrabble.viewmodel.game.BoardViewModel;

public final class BoardView extends GridPane {
    private final BoardViewModel vm;

    public BoardView(BoardViewModel vm) {
        this.vm = vm;
        setHgap(2);
        setVgap(2);
        for (int r = 0; r < 15; r++) for (int c = 0; c < 15; c++) add(makeCell(r, c), c, r);
        vm.refresh();
    }

    private StackPane makeCell(int r, int c) {
        Label letter = new Label();
        letter.textProperty().bind(vm.cell(r, c));
        letter.getStyleClass().add("cell-letter");

        String prem = vm.premiumAt(r, c); // "", "DW", "TW", "DL", "TL"
        Label bonus = new Label(prem);
        bonus.getStyleClass().add("cell-bonus");

        Label star = new Label("★");
        star.getStyleClass().add("cell-star");
        star.visibleProperty().bind(letter.textProperty().isEmpty().and(
                new SimpleBooleanProperty(r == 7 && c == 7)));

        // show premium text only when empty
        bonus.visibleProperty().bind(letter.textProperty().isEmpty());

        Rectangle bg = new Rectangle(40, 40);
        bg.getStyleClass().add("cell-bg");

        StackPane cell = new StackPane(bg, bonus, star, letter);
        cell.setMinSize(40, 40);
        cell.setPrefSize(40, 40);
        cell.setAlignment(Pos.CENTER);
        cell.getStyleClass().add("cell");

        // add premium class for CSS coloring
        String premiumClass = switch (prem) {
            case "DW" -> "dw";
            case "TW" -> "tw";
            case "DL" -> "dl";
            case "TL" -> "tl";
            default -> "np"; // normal/plain
        };
        cell.getStyleClass().add(premiumClass);

        cell.setOnDragOver(e -> {
            if (e.getDragboard().hasString()) e.acceptTransferModes(TransferMode.MOVE);
            e.consume();
        });
        cell.setOnDragDropped(e -> {
            var db = e.getDragboard();
            boolean ok = false;
            if (db.hasString()) {
                String[] parts = db.getString().split(":", 2);
                char ch = parts[0].charAt(0);
                Character blankAs = null;
                if (ch == '_') {
                    var d = new TextInputDialog();
                    d.setTitle("Blank Tile"); d.setHeaderText("Set blank letter (A–Z)");
                    var ans = d.showAndWait().orElse("");
                    if (!ans.isEmpty()) blankAs = Character.toUpperCase(ans.charAt(0));
                }
                ok = vm.drop(r, c, new Tile(ch, 0, ch == '_'), blankAs);

                // If placed, hide the source rack tile immediately
                if (ok && parts.length == 2) {
                    try {
                        int idx = Integer.parseInt(parts[1]);
                        var rack = cell.getScene().lookup("#rack");
                        if (rack instanceof javafx.scene.layout.HBox box &&
                                idx >= 0 && idx < box.getChildren().size()) {
                            var n = box.getChildren().get(idx);
                            n.setVisible(false);           // hide visually
                            n.setManaged(false);           // remove from layout flow
                        }
                    } catch (NumberFormatException ignore) { }
                }
            }
            e.setDropCompleted(ok);
            e.consume();
        });
        return cell;
    }
}