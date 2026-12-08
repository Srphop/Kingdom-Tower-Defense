package gui;

import application.Main;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import utils.SoundManager;

/**
 * The settings window for the volume and full screen.
 */
public class SettingsWindow extends Stage {
    private static final double MAX_VOLUME = 100;
    private static final int TITLE_SIZE = 28;
    private static final int FONT_SIZE = 15;
    private static final double FULL_BUTTON_WIDTH = 180;
    private static final double CLOSE_BUTTON_WIDTH = 150;
    private static final double ROOT_SPACING = 16;
    private static final double PAD_Y = 20;
    private static final double PAD_X = 30;
    private static final double WINDOW_WIDTH = 420;
    private static final double WINDOW_HEIGHT = 300;
    private static final double NAME_WIDTH = 120;
    private static final double SLIDER_WIDTH = 180;
    private static final double ROW_SPACING = 10;
    private static final double VALUE_WIDTH = 50;
    private static final String ROOT_STYLE = "-fx-background-color: linear-gradient(#2a1838, #140a1e); "
            + "-fx-border-color: #b8862e; -fx-border-width: 2;";

    /**
     * Creates the settings window.
     */
    public SettingsWindow() {
        setTitle("Settings");
        initOwner(Main.getStage());
        initModality(Modality.APPLICATION_MODAL);
        setResizable(false);
        VBox root = new VBox(ROOT_SPACING,
                Theme.createTitle("SETTINGS", TITLE_SIZE, Theme.GOLD),
                createMusicRow(),
                createEffectRow(),
                createFullScreenButton(),
                createCloseButton());
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(PAD_Y, PAD_X, PAD_Y, PAD_X));
        root.setStyle(ROOT_STYLE);
        setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
    }

    private HBox createMusicRow() {
        Slider musicSlider = new Slider(0, MAX_VOLUME, SoundManager.getMusicVolume() * MAX_VOLUME);
        Label musicValue = createValueLabel(musicSlider.getValue());
        musicSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            SoundManager.setMusicVolume(newValue.doubleValue() / MAX_VOLUME);
            musicValue.setText(toPercent(newValue.doubleValue()));
        });
        return createRow("Music", musicSlider, musicValue);
    }

    private HBox createEffectRow() {
        Slider effectSlider = new Slider(0, MAX_VOLUME, SoundManager.getEffectVolume() * MAX_VOLUME);
        Label effectValue = createValueLabel(effectSlider.getValue());
        effectSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            SoundManager.setEffectVolume(newValue.doubleValue() / MAX_VOLUME);
            effectValue.setText(toPercent(newValue.doubleValue()));
        });
        effectSlider.setOnMouseReleased(e -> SoundManager.play("shoot_cannon"));
        return createRow("Sound Effects", effectSlider, effectValue);
    }

    private Button createFullScreenButton() {
        Button fullButton = Theme.createButton(getFullScreenText(), FULL_BUTTON_WIDTH, FONT_SIZE);
        fullButton.setOnAction(e -> {
            SoundManager.play("click");
            Main.toggleFullScreen();
            fullButton.setText(getFullScreenText());
        });
        return fullButton;
    }

    private Button createCloseButton() {
        Button closeButton = Theme.createButton("CLOSE", CLOSE_BUTTON_WIDTH, FONT_SIZE);
        closeButton.setOnAction(e -> close());
        return closeButton;
    }

    private String getFullScreenText() {
        if (Main.isFullScreen()) {
            return "FULL SCREEN: ON";
        }
        return "FULL SCREEN: OFF";
    }

    private String toPercent(double value) {
        return (int) Math.round(value) + "%";
    }

    private HBox createRow(String name, Slider slider, Label value) {
        Label label = new Label(name);
        label.setFont(Font.font(Theme.FONT, FontWeight.BOLD, FONT_SIZE));
        label.setTextFill(Theme.TEXT);
        label.setPrefWidth(NAME_WIDTH);
        slider.setPrefWidth(SLIDER_WIDTH);
        HBox row = new HBox(ROW_SPACING, label, slider, value);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private Label createValueLabel(double value) {
        Label label = new Label(toPercent(value));
        label.setFont(Font.font(Theme.FONT, FontWeight.BOLD, FONT_SIZE));
        label.setTextFill(Theme.GOLD);
        label.setPrefWidth(VALUE_WIDTH);
        return label;
    }
}
