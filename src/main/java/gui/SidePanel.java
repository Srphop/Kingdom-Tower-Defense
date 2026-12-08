package gui;

import entity.tower.Tower;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import logic.GameLogic;
import logic.TowerType;
import logic.WaveManager;
import utils.SoundManager;
import utils.SpriteManager;

import java.util.ArrayList;

/**
 * The panel on the right with the stats, tower buttons, tower info and control buttons.
 */
public class SidePanel extends VBox {
    private static final String CLICK_SOUND = "click";
    private static final String SELECT_TITLE = "Select a tower";
    private static final String SELECT_HINT = "Click a tower on the map\nto upgrade or sell it.";
    private static final double PANEL_SPACING = 8;
    private static final double PANEL_PAD_WIDE = 12;
    private static final double PANEL_PAD_NARROW = 10;
    private static final double BOX_PAD_Y = 6;
    private static final double BOX_PAD_X = 8;
    private static final double STATS_SPACING = 3;
    private static final double GRID_GAP = 4;
    private static final int GRID_COLUMNS = 2;
    private static final int HEADER_FONT_SIZE = 15;
    private static final int INFO_FONT_SIZE = 12;
    private static final double INFO_MIN_HEIGHT = 64;
    private static final double INFO_BUTTON_WIDTH = 104;
    private static final double INFO_BUTTON_SPACING = 6;
    private static final double INFO_SPACING = 4;
    private static final double INFO_PADDING = 8;
    private static final double WAVE_BUTTON_WIDTH = 220;
    private static final int WAVE_FONT_SIZE = 16;
    private static final double WAVE_BUTTON_HEIGHT = 38;
    private static final double CONTROL_SPACING = 5;
    private static final int STAT_FONT_SIZE = 17;
    private static final double STAT_ICON_SIZE = 22;
    private static final double STAT_ROW_SPACING = 8;
    private static final int BUTTON_FONT_SIZE = 11;
    private static final double ICON_SIZE = 26;
    private static final double ICON_BUTTON_WIDTH = 70;
    private static final double ICON_BUTTON_HEIGHT = 34;
    private static final int FAST_SPEED = 2;

    private final GameScreen screen;
    private final GameLogic logic;
    private final ArrayList<TowerButton> towerButtons;
    private Label moneyLabel;
    private Label livesLabel;
    private Label waveLabel;
    private Label scoreLabel;
    private Label infoTitle;
    private Label infoStats;
    private Button upgradeButton;
    private Button sellButton;
    private Button waveButton;
    private Button speedButton;
    private Button pauseButton;
    private ImageView speedIcon;
    private ImageView speedOnIcon;
    private ImageView pauseIcon;
    private ImageView playIcon;

    /**
     * Creates the side panel.
     *
     * @param owner the game screen that holds this part
     * @param gameLogic the game logic to show and control
     */
    public SidePanel(GameScreen owner, GameLogic gameLogic) {
        this.screen = owner;
        this.logic = gameLogic;
        this.towerButtons = new ArrayList<TowerButton>();
        setPrefWidth(GameScreen.SIDE_WIDTH);
        setMinWidth(GameScreen.SIDE_WIDTH);
        setSpacing(PANEL_SPACING);
        setPadding(new Insets(PANEL_PAD_WIDE, PANEL_PAD_NARROW, PANEL_PAD_NARROW, PANEL_PAD_WIDE));
        setStyle(Theme.PANEL);
        getChildren().addAll(createStatsBox(), createHeader("BUILD"), createTowerGrid(),
                createHeader("TOWER INFO"), createInfoBox(), createWaveButton(), createControls());
    }

    private VBox createStatsBox() {
        moneyLabel = createStatLabel();
        livesLabel = createStatLabel();
        waveLabel = createStatLabel();
        scoreLabel = createStatLabel();
        VBox stats = new VBox(STATS_SPACING,
                createStatRow("icon_coin", moneyLabel),
                createStatRow("icon_heart", livesLabel),
                createStatRow("icon_wave", waveLabel),
                scoreLabel);
        stats.setPadding(new Insets(BOX_PAD_Y, BOX_PAD_X, BOX_PAD_Y, BOX_PAD_X));
        stats.setStyle(Theme.BOX);
        return stats;
    }

    private GridPane createTowerGrid() {
        GridPane towerGrid = new GridPane();
        towerGrid.setHgap(GRID_GAP);
        towerGrid.setVgap(GRID_GAP);
        TowerType[] types = TowerType.values();
        for (int i = 0; i < types.length; i++) {
            TowerButton button = new TowerButton(types[i]);
            button.setOnAction(e -> selectTowerType(button.getType()));
            towerButtons.add(button);
            towerGrid.add(button, i % GRID_COLUMNS, i / GRID_COLUMNS);
        }
        return towerGrid;
    }

    private VBox createInfoBox() {
        infoTitle = createHeader(SELECT_TITLE);
        infoStats = Theme.createText(SELECT_HINT, INFO_FONT_SIZE);
        infoStats.setMinHeight(INFO_MIN_HEIGHT);
        upgradeButton = createButton("UPGRADE", INFO_BUTTON_WIDTH);
        upgradeButton.setOnAction(e -> logic.upgradeTower(screen.getCanvas().getSelectedTower()));
        sellButton = createButton("SELL", INFO_BUTTON_WIDTH);
        sellButton.setOnAction(e -> sellSelectedTower());
        HBox infoButtons = new HBox(INFO_BUTTON_SPACING, upgradeButton, sellButton);
        VBox infoBox = new VBox(INFO_SPACING, infoTitle, infoStats, infoButtons);
        infoBox.setPadding(new Insets(INFO_PADDING));
        infoBox.setStyle(Theme.BOX);
        return infoBox;
    }

    private void sellSelectedTower() {
        if (logic.sellTower(screen.getCanvas().getSelectedTower())) {
            screen.getCanvas().clearSelection();
        }
    }

    private Button createWaveButton() {
        waveButton = createButton("START WAVE", WAVE_BUTTON_WIDTH);
        waveButton.setFont(Font.font(Theme.FONT, FontWeight.BOLD, WAVE_FONT_SIZE));
        waveButton.setPrefHeight(WAVE_BUTTON_HEIGHT);
        waveButton.setOnAction(e -> logic.startNextWave());
        return waveButton;
    }

    private HBox createControls() {
        speedIcon = createIcon("icon_speed");
        speedOnIcon = createIcon("icon_speed_on");
        pauseIcon = createIcon("icon_pause");
        playIcon = createIcon("icon_play_on");
        speedButton = createIconButton(speedIcon, "Speed x2");
        speedButton.setOnAction(e -> onSpeedClicked());
        pauseButton = createIconButton(pauseIcon, "Pause");
        pauseButton.setOnAction(e -> onPauseClicked());
        Button settingsButton = createIconButton(createIcon("icon_settings"), "Settings");
        settingsButton.setOnAction(e -> onSettingsClicked());
        return new HBox(CONTROL_SPACING, speedButton, pauseButton, settingsButton);
    }

    private Label createStatLabel() {
        Label label = new Label();
        label.setFont(Font.font(Theme.FONT, FontWeight.BOLD, STAT_FONT_SIZE));
        label.setTextFill(Theme.TEXT);
        return label;
    }

    private HBox createStatRow(String icon, Label label) {
        ImageView image = new ImageView(SpriteManager.get(icon));
        image.setFitWidth(STAT_ICON_SIZE);
        image.setFitHeight(STAT_ICON_SIZE);
        HBox row = new HBox(STAT_ROW_SPACING, image, label);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private Label createHeader(String text) {
        Label label = new Label(text);
        label.setFont(Font.font(Theme.FONT, FontWeight.BOLD, HEADER_FONT_SIZE));
        label.setTextFill(Theme.GOLD);
        return label;
    }

    private Button createButton(String text, double width) {
        return Theme.createButton(text, width, BUTTON_FONT_SIZE);
    }

    private ImageView createIcon(String name) {
        ImageView icon = new ImageView(SpriteManager.get(name));
        icon.setFitWidth(ICON_SIZE);
        icon.setFitHeight(ICON_SIZE);
        return icon;
    }

    private Button createIconButton(ImageView icon, String tip) {
        Button button = createButton("", ICON_BUTTON_WIDTH);
        button.setGraphic(icon);
        button.setPrefHeight(ICON_BUTTON_HEIGHT);
        button.setTooltip(new Tooltip(tip));
        return button;
    }

    private void onSpeedClicked() {
        SoundManager.play(CLICK_SOUND);
        screen.changeSpeed();
    }

    private void onPauseClicked() {
        SoundManager.play(CLICK_SOUND);
        screen.togglePause();
    }

    private void onSettingsClicked() {
        SoundManager.play(CLICK_SOUND);
        screen.openSettings();
    }

    private void selectTowerType(TowerType type) {
        SoundManager.play(CLICK_SOUND);
        if (screen.getCanvas().getPlacingType() == type) {
            screen.getCanvas().setPlacingType(null);
        } else if (logic.isUnlocked(type) && logic.getMoney() >= type.getCost()) {
            screen.getCanvas().setPlacingType(type);
        }
    }

    /**
     * Updates every label and button to match the game.
     */
    public void refresh() {
        moneyLabel.setText("Gold: " + logic.getMoney());
        livesLabel.setText("Lives: " + logic.getLives());
        waveLabel.setText("Wave: " + logic.getWave() + " / " + WaveManager.MAX_WAVE);
        scoreLabel.setText("Score: " + logic.getScore());
        refreshTowerButtons();
        refreshTowerInfo();
        refreshWaveButton();
        refreshControls();
    }

    private void refreshTowerButtons() {
        TowerType placing = screen.getCanvas().getPlacingType();
        for (TowerButton button : towerButtons) {
            TowerType type = button.getType();
            boolean isAffordable = logic.getMoney() >= type.getCost();
            button.updateLook(type == placing, isAffordable, logic.isUnlocked(type));
        }
    }

    private void refreshWaveButton() {
        boolean isStartable = !logic.isWaveRunning() && !logic.getWaveManager().isLastWave();
        waveButton.setDisable(!isStartable);
        if (logic.isWaveRunning()) {
            waveButton.setText("WAVE IN PROGRESS...");
        } else {
            waveButton.setText("START WAVE " + (logic.getWave() + 1));
        }
        Theme.updateButton(waveButton);
    }

    private void refreshControls() {
        if (screen.getSpeed() == FAST_SPEED) {
            speedButton.setGraphic(speedOnIcon);
            Theme.setActive(speedButton);
        } else {
            speedButton.setGraphic(speedIcon);
            Theme.updateButton(speedButton);
        }
        if (screen.isPaused()) {
            pauseButton.setGraphic(playIcon);
            Theme.setActive(pauseButton);
        } else {
            pauseButton.setGraphic(pauseIcon);
            Theme.updateButton(pauseButton);
        }
    }

    private void refreshTowerInfo() {
        Tower tower = screen.getCanvas().getSelectedTower();
        if (tower == null) {
            showEmptyInfo();
            return;
        }
        infoTitle.setText(tower.getName() + "  (Lv " + tower.getLevel() + ")");
        String fireRate = String.format("%.1f", 1.0 / tower.getFireDelay());
        infoStats.setText("Damage: " + tower.getDamage() + "\nRange: " + (int) tower.getRange()
                + "\nShots/sec: " + fireRate + "\n" + tower.getSpecialInfo());
        sellButton.setDisable(false);
        sellButton.setText("SELL $" + tower.getSellValue());
        refreshUpgradeButton(tower);
        Theme.updateButton(upgradeButton);
        Theme.updateButton(sellButton);
    }

    private void refreshUpgradeButton(Tower tower) {
        if (tower.canUpgrade()) {
            upgradeButton.setText("UP $" + tower.getUpgradeCost());
            upgradeButton.setDisable(logic.getMoney() < tower.getUpgradeCost());
        } else {
            upgradeButton.setText("MAX LEVEL");
            upgradeButton.setDisable(true);
        }
    }

    private void showEmptyInfo() {
        infoTitle.setText(SELECT_TITLE);
        infoStats.setText(SELECT_HINT);
        upgradeButton.setDisable(true);
        sellButton.setDisable(true);
        Theme.updateButton(upgradeButton);
        Theme.updateButton(sellButton);
    }
}
