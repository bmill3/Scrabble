package scrabble.view.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import scrabble.service.GuiGameService;
import scrabble.service.impl.GuiGameServiceAdapter;
import scrabble.view.gui.parts.RootView;
import scrabble.viewmodel.game.GameViewModel;

public final class GameApp extends Application {
    @Override public void start(Stage stage) {
        GuiGameService service = new GuiGameServiceAdapter(); // TODO: inject real deps
        GameViewModel vm = new GameViewModel(service);

        RootView root = new RootView(vm);
        stage.setTitle("Scrabble");
        stage.setScene(new Scene(root, 1100, 800));
        stage.show();

        vm.newGame("sowpods.txt"); // TODO: classpath load or picker
    }
    public static void main(String[] args) { launch(args); }
}