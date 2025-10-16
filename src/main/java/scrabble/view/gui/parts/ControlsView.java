package scrabble.view.gui.parts;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import scrabble.viewmodel.game.GameViewModel;

public final class ControlsView extends VBox {
    public ControlsView(GameViewModel vm) {
        setSpacing(10); setPadding(new Insets(10));

        var p0 = new Label(); p0.textProperty().bind(vm.p0Score().asString("P1: %d"));
        var p1 = new Label(); p1.textProperty().bind(vm.p1Score().asString("P2: %d"));
        var bag = new Label(); bag.textProperty().bind(vm.bagCount().asString("Bag: %d"));
        var turn = new Label(); turn.textProperty().bind(vm.currentPlayer().asString("Turn: P%d").map(x -> x.intValue()+1+""));

        var play = new Button("Play"); play.setOnAction(e -> vm.play());
        var exch = new Button("Exchange"); exch.setOnAction(e -> {/* TODO: pop chooser → vm.exchange(...) */});
        var pass = new Button("Pass"); pass.setOnAction(e -> vm.pass());
        var recall = new Button("Recall"); recall.setOnAction(e -> vm.recall());
        var shuffle = new Button("Shuffle"); shuffle.setOnAction(e -> vm.shuffle());

        var status = new Label(); status.textProperty().bind(vm.status());

        getChildren().addAll(p0,p1,bag,turn,new Separator(),play,exch,pass,recall,shuffle,new Separator(),status);
    }
}