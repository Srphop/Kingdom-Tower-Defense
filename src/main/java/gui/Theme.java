package gui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Shared colours, styles and helper methods for the look of the game.
 */
public class Theme {
    /** The gold colour for titles. */
    public static final Color GOLD = Color.rgb(240, 196, 90);
    /** The light gold colour. */
    public static final Color LIGHT_GOLD = Color.rgb(255, 226, 150);
    /** The colour of normal text. */
    public static final Color TEXT = Color.rgb(236, 224, 240);
    /** The font used in the game. */
    public static final String FONT = "Georgia";

    /** The style of the side panel. */
    public static final String PANEL = "-fx-background-color: linear-gradient(#2a1838, #140a1e); "
            + "-fx-border-color: #b8862e; -fx-border-width: 0 0 0 3;";
    /** The style of the boxes in the side panel. */
    public static final String BOX = "-fx-background-color: rgba(10,4,18,0.55); -fx-background-radius: 8; "
            + "-fx-border-color: #6b4a2a; -fx-border-radius: 8;";
    /** The style of the dark pause and end screens. */
    public static final String OVERLAY = "-fx-background-color: rgba(12,4,20,0.78);";

    private static final double TITLE_SHADOW_RADIUS = 10;
    private static final double TITLE_SHADOW_SPREAD = 0.4;
    private static final String HAND_CURSOR = "-fx-cursor: hand;";

    private static final String BUTTON = "-fx-background-color: linear-gradient(#3a2150, #1d0f2b); "
            + "-fx-text-fill: #f0c45a; -fx-background-radius: 8; "
            + "-fx-border-color: #c8973a; -fx-border-width: 2; -fx-border-radius: 8; "
            + HAND_CURSOR;
    private static final String BUTTON_HOVER = "-fx-background-color: linear-gradient(#8b1e2d, #4a0f1a); "
            + "-fx-text-fill: #ffe296; -fx-background-radius: 8; "
            + "-fx-border-color: #ffd36b; -fx-border-width: 2; -fx-border-radius: 8; "
            + HAND_CURSOR;
    private static final String BUTTON_ACTIVE = "-fx-background-color: linear-gradient(#ffe296, #d9a53f); "
            + "-fx-background-radius: 8; -fx-border-color: #fff6d8; "
            + "-fx-border-width: 2; -fx-border-radius: 8; -fx-cursor: hand;";
    private static final String BUTTON_DISABLED = "-fx-background-color: #2a2430; -fx-text-fill: #7a7280; "
            + "-fx-background-radius: 8; -fx-border-color: #4a4250; "
            + "-fx-border-width: 2; -fx-border-radius: 8;";

    /**
     * Creates a button in the game style.
     *
     * @param text the text on the button or label
     * @param width the width of the button
     * @param fontSize the font size
     * @return the new button
     */
    public static Button createButton(String text, double width, int fontSize) {
        Button button = new Button(text);
        button.setPrefWidth(width);
        button.setFont(Font.font(FONT, FontWeight.BOLD, fontSize));
        button.setStyle(BUTTON);
        button.setOnMouseEntered(e -> {
            if (!button.isDisabled()) {
                button.setStyle(BUTTON_HOVER);
            }
        });
        button.setOnMouseExited(e -> updateButton(button));
        return button;
    }

    /**
     * Sets the normal or disabled style of a button.
     *
     * @param button the button to change
     */
    public static void updateButton(Button button) {
        if (button.isDisabled()) {
            button.setStyle(BUTTON_DISABLED);
        } else if (!button.isHover()) {
            button.setStyle(BUTTON);
        }
    }

    /**
     * Highlights a button to show it is turned on.
     *
     * @param button the button to change
     */
    public static void setActive(Button button) {
        button.setStyle(BUTTON_ACTIVE);
    }

    /**
     * Creates a big title label with a shadow.
     *
     * @param text the text on the button or label
     * @param size the font size
     * @param color the colour of the text
     * @return the new label
     */
    public static Label createTitle(String text, int size, Color color) {
        Label label = new Label(text);
        label.setFont(Font.font(FONT, FontWeight.BOLD, size));
        label.setTextFill(color);
        DropShadow shadow = new DropShadow(TITLE_SHADOW_RADIUS, Color.BLACK);
        shadow.setSpread(TITLE_SHADOW_SPREAD);
        label.setEffect(shadow);
        return label;
    }

    /**
     * Creates a normal text label.
     *
     * @param text the text on the button or label
     * @param size the font size
     * @return the new label
     */
    public static Label createText(String text, int size) {
        Label label = new Label(text);
        label.setFont(Font.font(FONT, size));
        label.setTextFill(TEXT);
        return label;
    }
}
