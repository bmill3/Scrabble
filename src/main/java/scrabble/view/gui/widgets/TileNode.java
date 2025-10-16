package scrabble.view.gui.widgets;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public final class TileNode extends StackPane {
    public TileNode(char ch) {
        Label l = new Label(ch=='_' ? " " : String.valueOf(ch));
        setAlignment(Pos.CENTER);
        setMinSize(38,38); setPrefSize(38,38);
        getChildren().add(l);
        getStyleClass().add("tile");
    }
}