package scrabble.view.gui.parts;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import scrabble.viewmodel.game.GameViewModel;
import scrabble.service.ActionResult;

public final class ControlsView extends VBox {
    public ControlsView(GameViewModel vm) {
        setSpacing(10);
        setPadding(new Insets(10));

        var p0 = new Label(); p0.textProperty().bind(vm.p0Score().asString("P1: %d"));
        var p1 = new Label(); p1.textProperty().bind(vm.p1Score().asString("P2: %d"));
        var bag = new Label(); bag.textProperty().bind(vm.bagCount().asString("Bag: %d"));
        var turn = new Label(); turn.textProperty().bind(vm.currentPlayer().add(1).asString("Turn: P%d"));

        var play = new Button("Play");
        play.setOnAction(e -> {
            ActionResult ar = vm.play();
            if (!ar.ok()) new Alert(Alert.AlertType.WARNING, ar.message()).showAndWait();
            else new Alert(Alert.AlertType.INFORMATION, ar.message()).showAndWait();
        });

        var exch = new Button("Exchange");
        exch.setOnAction(e -> {
            TextInputDialog d = new TextInputDialog();
            d.setTitle("Exchange Tiles");
            d.setHeaderText("Enter rack indexes to exchange (0–6), comma-separated");
            d.setContentText("Indexes:");
            var ans = d.showAndWait().orElse("");
            if (ans.isBlank()) return;
            var idx = new java.util.ArrayList<Integer>();
            for (String s : ans.split(",")) {
                try { idx.add(Integer.parseInt(s.trim())); } catch (NumberFormatException ignore) {}
            }
            var ar = vm.exchange(idx);
            new Alert(ar.ok() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING, ar.message()).showAndWait();
        });
        var pass = new Button("Pass"); pass.setOnAction(e -> vm.pass());
        var recall = new Button("Recall"); recall.setOnAction(e -> vm.recall());
        var shuffle = new Button("Shuffle"); shuffle.setOnAction(e -> vm.shuffle());

        var status = new Label(); status.textProperty().bind(vm.status());

        getChildren().addAll(p0,p1,bag,turn,new Separator(),
                play,exch,pass,recall,shuffle,new Separator(),status);

        play.disableProperty().addListener((obs, oldV, newV) -> {}); // no-op to keep fx happy

        Runnable maybeGameOver = () -> {
            if (vm.gameOver()) {
                new Alert(Alert.AlertType.INFORMATION, vm.gameOverText()).showAndWait();
                play.setDisable(true);
                pass.setDisable(true);
                exch.setDisable(true);
                recall.setDisable(true);
                shuffle.setDisable(true);
            }
        };

        play.setOnAction(e -> {
            var ar = vm.play();
            if (!ar.ok()) new Alert(Alert.AlertType.WARNING, ar.message()).showAndWait();
            else new Alert(Alert.AlertType.INFORMATION, ar.message()).showAndWait();
            maybeGameOver.run();
        });

        pass.setOnAction(e -> { vm.pass(); maybeGameOver.run(); });
    }
}
