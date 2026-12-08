package gui;

import application.Main;
import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import logic.GameLogic;
import logic.GameMap;
import logic.TowerType;
import logic.WaveManager;
import utils.SoundManager;

/**
 * The game screen. It holds the canvas and the side panel and runs the game loop.
 */
public class GameScreen extends StackPane {
    /** The width of the side panel. */
    public static final int SIDE_WIDTH = 240;
    /** The width of the whole game screen. */
    public static final int WIDTH = GameMap.WIDTH + SIDE_WIDTH;
    /** The height of the whole game screen. */
    public static final int HEIGHT = GameMap.HEIGHT;

    private static final double OVERLAY_SPACING = 16;
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;
    private static final double MAX_DT = 0.05;
    private static final Color GAME_OVER_COLOR = Color.rgb(220, 60, 60);
    private static final int TITLE_SIZE = 70;
    private static final int INFO_SIZE = 24;
    private static final double OVERLAY_BUTTON_WIDTH = 240;
    private static final int OVERLAY_BUTTON_FONT = 20;
    private static final int FAST_SPEED = 2;

    private final GameLogic logic;
    private final GameCanvas canvas;
    private final SidePanel sidePanel;
    private final VBox overlay;
    private AnimationTimer timer;
    private long lastTime;
    private boolean isPaused;
    private int speed;
    private int lastWave;
    private boolean isWaveRunningBefore;
    private boolean isEndShown;
    private int lastUnlocked;

    /**
     * Creates a new game screen with a new game.
     */
    public GameScreen() {
        logic = new GameLogic();
        canvas = new GameCanvas(this, logic);
        sidePanel = new SidePanel(this, logic);
        speed = 1;
        lastUnlocked = logic.countUnlocked();

        BorderPane root = new BorderPane();
        root.setCenter(canvas);
        root.setRight(sidePanel);

        overlay = new VBox(OVERLAY_SPACING);
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle(Theme.OVERLAY);
        overlay.setVisible(false);

        getChildren().addAll(root, overlay);
    }

    /**
     * Starts the game loop.
     */
    public void start() {
        lastTime = 0;
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                }
                double dt = (now - lastTime) / NANOS_PER_SECOND;
                lastTime = now;
                gameLoop(Math.min(dt, MAX_DT));
            }
        };
        timer.start();
    }

    private void gameLoop(double dt) {
        if (!isPaused) {
            for (int i = 0; i < speed; i++) {
                logic.update(dt);
            }
            canvas.updateBanner(dt);
        }
        checkWaveMessages();
        checkMusic();
        canvas.render();
        sidePanel.refresh();
        checkGameEnd();
    }

    private void checkWaveMessages() {
        if (logic.getWave() != lastWave) {
            lastWave = logic.getWave();
            canvas.showBanner("WAVE " + lastWave);
        }
        if (isWaveRunningBefore && !logic.isWaveRunning() && !logic.isVictory() && !logic.isGameOver()) {
            String newTower = findNewTower();
            if (newTower != null) {
                canvas.showBanner("NEW TOWER UNLOCKED: " + newTower);
                SoundManager.play("upgrade");
            } else {
                canvas.showBanner("WAVE CLEARED!  +" + GameLogic.WAVE_BONUS + " GOLD");
            }
        }
        isWaveRunningBefore = logic.isWaveRunning();
    }

    private String findNewTower() {
        int unlocked = logic.countUnlocked();
        String newTower = null;
        if (unlocked != lastUnlocked) {
            lastUnlocked = unlocked;
            newTower = findTowerForWave(logic.getWavesCleared());
        }
        return newTower;
    }

    private String findTowerForWave(int wave) {
        String name = null;
        for (TowerType type : TowerType.values()) {
            if (type.getUnlockAfterWave() == wave) {
                name = type.getDisplayName();
            }
        }
        return name;
    }

    private void checkMusic() {
        if (logic.hasBoss()) {
            SoundManager.playMusic(SoundManager.BOSS_MUSIC);
        }
    }

    private void checkGameEnd() {
        if (isEndShown) {
            return;
        }
        if (logic.isGameOver()) {
            isEndShown = true;
            SoundManager.stopMusic();
            showEndOverlay("GAME OVER", GAME_OVER_COLOR);
        } else if (logic.isVictory()) {
            isEndShown = true;
            SoundManager.stopMusic();
            showEndOverlay("VICTORY!", Theme.GOLD);
        }
    }

    private void showEndOverlay(String text, Color color) {
        overlay.getChildren().clear();
        Label title = createTitle(text, color);
        String result = "Wave " + logic.getWave() + " / " + WaveManager.MAX_WAVE
                + "     Score " + logic.getScore();
        Label info = Theme.createText(result, INFO_SIZE);
        Button again = createOverlayButton("PLAY AGAIN");
        again.setOnAction(e -> {
            stop();
            Main.showGame();
        });
        overlay.getChildren().addAll(title, info, again, createMenuButton());
        overlay.setVisible(true);
    }

    /**
     * Pauses or resumes the game.
     */
    public void togglePause() {
        if (logic.isGameOver() || logic.isVictory()) {
            return;
        }
        isPaused = !isPaused;
        if (isPaused) {
            showPauseOverlay();
        } else {
            overlay.setVisible(false);
        }
    }

    private void showPauseOverlay() {
        overlay.getChildren().clear();
        Label title = createTitle("PAUSED", Theme.LIGHT_GOLD);
        Button resume = createOverlayButton("RESUME");
        resume.setOnAction(e -> togglePause());
        Button settings = createOverlayButton("SETTINGS");
        settings.setOnAction(e -> new SettingsWindow().showAndWait());
        overlay.getChildren().addAll(title, resume, settings, createMenuButton());
        overlay.setVisible(true);
    }

    private Button createMenuButton() {
        Button menu = createOverlayButton("MAIN MENU");
        menu.setOnAction(e -> {
            stop();
            Main.showMenu();
        });
        return menu;
    }

    private Label createTitle(String text, Color color) {
        return Theme.createTitle(text, TITLE_SIZE, color);
    }

    private Button createOverlayButton(String text) {
        Button button = Theme.createButton(text, OVERLAY_BUTTON_WIDTH, OVERLAY_BUTTON_FONT);
        button.setOnMouseClicked(e -> SoundManager.play("click"));
        return button;
    }

    /**
     * Opens the settings window and pauses the game while it is open.
     */
    public void openSettings() {
        boolean isPausedBefore = isPaused;
        if (!logic.isGameOver() && !logic.isVictory()) {
            isPaused = true;
        }
        new SettingsWindow().showAndWait();
        isPaused = isPausedBefore;
    }

    /**
     * Stops the game loop.
     */
    public void stop() {
        if (timer != null) {
            timer.stop();
        }
    }

    /**
     * Switches the game speed between x1 and x2.
     */
    public void changeSpeed() {
        if (speed == 1) {
            speed = FAST_SPEED;
        } else {
            speed = 1;
        }
    }

    /**
     * Returns the game speed.
     *
     * @return 1 or 2
     */
    public int getSpeed() {
        return speed;
    }

    /**
     * Checks whether the game is paused.
     *
     * @return true if it is paused
     */
    public boolean isPaused() {
        return isPaused;
    }

    /**
     * Returns the game canvas.
     *
     * @return the game canvas
     */
    public GameCanvas getCanvas() {
        return canvas;
    }

    /**
     * Returns the side panel.
     *
     * @return the side panel
     */
    public SidePanel getSidePanel() {
        return sidePanel;
    }
}
