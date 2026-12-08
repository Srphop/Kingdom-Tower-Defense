package gui;

import application.Main;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import utils.SoundManager;
import utils.SpriteManager;

/**
 * The main menu with the logo and the menu buttons.
 */
public class StartScreen extends StackPane {
    private static final String CLICK_SOUND = "click";
    private static final double LOGO_WIDTH = 372;
    private static final double LOGO_SHADOW = 14;
    private static final int SUBTITLE_SIZE = 18;
    private static final double SUBTITLE_SHADOW = 8;
    private static final double BUTTON_WIDTH = 260;
    private static final int BUTTON_FONT_SIZE = 22;
    private static final double BOX_SPACING = 14;
    private static final double BOX_WIDTH = 420;
    private static final double BOX_HEIGHT = 510;
    private static final double BOX_PADDING = 24;
    private static final double BOX_LEFT_MARGIN = 90;
    private static final String BOX_STYLE = "-fx-background-color: rgba(12,4,20,0.6); -fx-background-radius: 14; "
            + "-fx-border-color: #b8862e; -fx-border-width: 2; -fx-border-radius: 14;";
    private static final String HOW_TO_PLAY = "1. Click a tower on the right, then click on the grass to build it.\n"
            + "2. Press START WAVE to send the monsters.\n"
            + "3. Kill monsters to earn gold. Clear a wave to get bonus gold.\n"
            + "4. Click a tower to see its range, UPGRADE it (max level 3) or SELL it.\n"
            + "5. Right click to cancel building.\n"
            + "6. New towers unlock as you clear more waves.\n"
            + "7. Scroll the mouse wheel to zoom, drag the map to move around.\n"
            + "8. Press F11 for full screen.\n\n"
            + "- Archer Tower: cheap and fast\n"
            + "- Cannon Tower: splash damage to a group (after wave 1)\n"
            + "- Ballista Tower: heavy bolt, long range (after wave 2)\n"
            + "- Ice Tower: slows monsters down (after wave 3)\n"
            + "- Fire Tower: burns monsters, ignores armor (after wave 5)\n"
            + "- Lightning Tower: chain lightning that stuns (after wave 7)\n\n"
            + "Undead Soldier: normal\n"
            + "Skeleton Archer: fast, resists ice\n"
            + "Dark Knight: heavy armor\n"
            + "Demon Brute: very strong, runs faster when hurt\n"
            + "Inferno Dragon: boss, resists ice, fire and stun!";

    /**
     * Creates the main menu.
     */
    public StartScreen() {
        setPrefSize(GameScreen.WIDTH, GameScreen.HEIGHT);
        ImageView background = new ImageView(SpriteManager.get("menu_bg"));
        background.setFitWidth(GameScreen.WIDTH);
        background.setFitHeight(GameScreen.HEIGHT);
        VBox box = new VBox(BOX_SPACING, createLogo(), createSubtitle(), createPlayButton(),
                createHowButton(), createSettingsButton(), createExitButton());
        box.setAlignment(Pos.CENTER);
        box.setMaxSize(BOX_WIDTH, BOX_HEIGHT);
        box.setPadding(new Insets(BOX_PADDING));
        box.setStyle(BOX_STYLE);
        StackPane.setAlignment(box, Pos.CENTER_LEFT);
        StackPane.setMargin(box, new Insets(0, 0, 0, BOX_LEFT_MARGIN));
        getChildren().addAll(background, box);
    }

    private ImageView createLogo() {
        ImageView logo = new ImageView(SpriteManager.get("logo"));
        logo.setFitWidth(LOGO_WIDTH);
        logo.setPreserveRatio(true);
        logo.setEffect(new DropShadow(LOGO_SHADOW, Color.BLACK));
        return logo;
    }

    private Label createSubtitle() {
        Label subtitle = Theme.createText("Defend the castle from the dark army", SUBTITLE_SIZE);
        subtitle.setEffect(new DropShadow(SUBTITLE_SHADOW, Color.BLACK));
        return subtitle;
    }

    private Button createMenuButton(String text) {
        return Theme.createButton(text, BUTTON_WIDTH, BUTTON_FONT_SIZE);
    }

    private Button createPlayButton() {
        Button playButton = createMenuButton("PLAY");
        playButton.setOnAction(e -> {
            SoundManager.play(CLICK_SOUND);
            Main.showGame();
        });
        return playButton;
    }

    private Button createHowButton() {
        Button howButton = createMenuButton("HOW TO PLAY");
        howButton.setOnAction(e -> {
            SoundManager.play(CLICK_SOUND);
            showHowToPlay();
        });
        return howButton;
    }

    private Button createSettingsButton() {
        Button settingsButton = createMenuButton("SETTINGS");
        settingsButton.setOnAction(e -> {
            SoundManager.play(CLICK_SOUND);
            new SettingsWindow().showAndWait();
        });
        return settingsButton;
    }

    private Button createExitButton() {
        Button exitButton = createMenuButton("EXIT");
        exitButton.setOnAction(e -> System.exit(0));
        return exitButton;
    }

    private void showHowToPlay() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(Main.getStage());
        alert.setTitle("How to Play");
        alert.setHeaderText("Defend the castle!");
        alert.setContentText(HOW_TO_PLAY);
        alert.showAndWait();
    }
}
