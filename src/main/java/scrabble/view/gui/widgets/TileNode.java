package scrabble.view.gui.widgets;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public final class TileNode extends StackPane {
    public TileNode(char ch) {
        var l = new Label(ch == '_' ? " " : String.valueOf(ch));
        l.getStyleClass().add("tile-letter");
        setAlignment(Pos.CENTER);
        setMinSize(40, 40);
        setPrefSize(40, 40);
        setMaxSize(40, 40);
        getStyleClass().add("tile");
        getChildren().add(l);
    }
}