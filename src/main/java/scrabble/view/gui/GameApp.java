package scrabble.view.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import scrabble.service.GuiGameService;
import scrabble.service.impl.GuiGameServiceAdapter;
import scrabble.view.gui.parts.RootView;
import scrabble.viewmodel.game.GameViewModel;

import java.util.Objects;

public final class GameApp extends Application {
    @Override public void start(Stage stage) {
        GuiGameService service = new GuiGameServiceAdapter();
        GameViewModel vm = new GameViewModel(service);

        String dictionary = getParameters().getUnnamed().isEmpty() ? "sowpods.txt" : getParameters().getUnnamed().get(0);
        vm.newGame(dictionary);

        RootView root = new RootView(vm);
        Scene scene = new Scene(root, 1100, 800);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/scrabble/style/app.css")).toExternalForm());
        stage.setTitle("Scrabble"); stage.setScene(scene); stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}