package gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import logic.TowerType;
import utils.SpriteManager;

/**
 * A button for building one type of tower.
 */
public class TowerButton extends Button {
    private static final String HAND_CURSOR = "-fx-cursor: hand;";
    private static final String NORMAL = "-fx-background-color: linear-gradient(#3a2150, #1d0f2b); "
            + "-fx-text-fill: #f0c45a; -fx-background-radius: 8; "
            + "-fx-border-color: #8a6428; -fx-border-radius: 8; -fx-border-width: 2; "
            + HAND_CURSOR;
    private static final String SELECTED = "-fx-background-color: linear-gradient(#8b1e2d, #4a0f1a); "
            + "-fx-text-fill: #ffe296; -fx-background-radius: 8; "
            + "-fx-border-color: #ffd36b; -fx-border-radius: 8; -fx-border-width: 2; "
            + HAND_CURSOR;
    private static final String DISABLED = "-fx-background-color: #221c28; -fx-text-fill: #77707f; "
            + "-fx-background-radius: 8; -fx-border-color: #3d3545; "
            + "-fx-border-radius: 8; -fx-border-width: 2;";

    private static final double ICON_WIDTH = 34;
    private static final double ICON_HEIGHT = 38;
    private static final double GREY_BRIGHTNESS = -0.45;
    private static final int FONT_SIZE = 12;
    private static final double BUTTON_WIDTH = 108;
    private static final double BUTTON_HEIGHT = 54;

    private final TowerType type;
    private final ImageView icon;
    private final ColorAdjust grey;

    /**
     * Creates a button for a tower type.
     *
     * @param towerType the tower type of this button
     */
    public TowerButton(TowerType towerType) {
        this.type = towerType;
        icon = new ImageView(SpriteManager.get(towerType.getImageName()));
        icon.setFitWidth(ICON_WIDTH);
        icon.setFitHeight(ICON_HEIGHT);
        grey = new ColorAdjust();
        grey.setSaturation(-1);
        grey.setBrightness(GREY_BRIGHTNESS);
        setGraphic(icon);
        setText(getNormalText());
        setFont(Font.font(Theme.FONT, FontWeight.BOLD, FONT_SIZE));
        setPrefSize(BUTTON_WIDTH, BUTTON_HEIGHT);
        setAlignment(Pos.CENTER_LEFT);
        setStyle(NORMAL);
    }

    private String getNormalText() {
        return type.getDisplayName().replace(" Tower", "") + "\n$" + type.getCost();
    }

    /**
     * Changes the look of the button to match the game.
     *
     * @param isSelected true if this type is being built
     * @param isAffordable true if the player has enough gold
     * @param isUnlocked true if this type is unlocked
     */
    public void updateLook(boolean isSelected, boolean isAffordable, boolean isUnlocked) {
        if (!isUnlocked) {
            icon.setEffect(grey);
            setText("LOCKED\nwave " + type.getUnlockAfterWave());
            setStyle(DISABLED);
            return;
        }
        icon.setEffect(null);
        setText(getNormalText());
        if (!isAffordable) {
            setStyle(DISABLED);
        } else if (isSelected) {
            setStyle(SELECTED);
        } else {
            setStyle(NORMAL);
        }
    }

    /**
     * Returns the tower type of this button.
     *
     * @return the tower type
     */
    public TowerType getType() {
        return type;
    }
}
