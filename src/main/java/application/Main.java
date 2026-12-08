package application;

import gui.GameScreen;
import gui.StartScreen;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import utils.SoundManager;

/**
 * The JavaFX application that owns the window and switches between the menu and the game.
 */
public class Main extends Application {
    private static Stage stage;
    private static Scene scene;
    private static Group content;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Kingdom Tower Defense");
        stage.setResizable(false);
        stage.setOnCloseRequest(e -> System.exit(0));
        stage.setFullScreenExitHint("Press F11 or ESC to exit full screen");
        stage.setScene(createScene());
        SoundManager.setEnabled(true);
        SoundManager.preloadMusic();
        showMenu();
        stage.show();
    }

    private static Scene createScene() {
        content = new Group();
        StackPane root = new StackPane(content);
        root.setStyle("-fx-background-color: black;");
        scene = new Scene(root, GameScreen.WIDTH, GameScreen.HEIGHT);
        scene.widthProperty().addListener((obs, oldValue, newValue) -> fitToWindow());
        scene.heightProperty().addListener((obs, oldValue, newValue) -> fitToWindow());
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.F11) {
                toggleFullScreen();
            }
        });
        return scene;
    }

    private static void fitToWindow() {
        double scaleX = scene.getWidth() / GameScreen.WIDTH;
        double scaleY = scene.getHeight() / GameScreen.HEIGHT;
        double scale = Math.min(scaleX, scaleY);
        content.setScaleX(scale);
        content.setScaleY(scale);
    }

    /**
     * Switches the window between full screen and normal size.
     */
    public static void toggleFullScreen() {
        stage.setFullScreen(!stage.isFullScreen());
    }

    /**
     * Checks whether the window is in full screen.
     *
     * @return true if the window is in full screen
     */
    public static boolean isFullScreen() {
        return stage.isFullScreen();
    }

    /**
     * Returns the main window.
     *
     * @return the main stage
     */
    public static Stage getStage() {
        return stage;
    }

    /**
     * Shows the main menu and plays the menu music.
     */
    public static void showMenu() {
        SoundManager.playMusic(SoundManager.MENU_MUSIC);
        content.getChildren().setAll(new StartScreen());
    }

    /**
     * Starts a new game and shows the game screen.
     */
    public static void showGame() {
        SoundManager.playMusic(SoundManager.GAME_MUSIC);
        GameScreen screen = new GameScreen();
        content.getChildren().setAll(screen);
        screen.start();
    }

    /**
     * Starts the game.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
