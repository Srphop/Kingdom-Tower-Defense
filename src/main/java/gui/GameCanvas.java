package gui;

import entity.bullet.Bullet;
import entity.effect.Effect;
import entity.enemy.Enemy;
import entity.tower.Tower;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import logic.GameLogic;
import logic.GameMap;
import logic.TowerType;
import utils.ColorUtils;
import utils.SoundManager;
import utils.SpriteManager;

/**
 * The canvas that draws the map and everything on it. It also handles clicks, zoom and drag.
 */
public class GameCanvas extends Canvas {
    /** The smallest zoom level. */
    public static final double MIN_ZOOM = 1.0;
    /** The biggest zoom level. */
    public static final double MAX_ZOOM = 2.5;

    private static final String CLICK_SOUND = "click";
    private static final double ZOOM_STEP = 1.1;
    private static final double GHOST_ALPHA = 0.65;
    private static final double BANNER_TIME = 2.0;
    private static final Color BANNER_BACK = Color.rgb(15, 5, 25);
    private static final double BANNER_BACK_ALPHA = 0.7;
    private static final Color BANNER_LINE = Color.rgb(184, 134, 46);
    private static final double BANNER_TOP = 42;
    private static final double BANNER_HEIGHT = 74;
    private static final double BANNER_BOTTOM = 30;
    private static final int BANNER_FONT_SIZE = 40;
    private static final double SHADOW_DROP = 10;
    private static final double TEXT_DROP = 8;

    private final GameScreen screen;
    private final GameLogic logic;
    private TowerType placingType;
    private Tower selectedTower;
    private double mouseX;
    private double mouseY;
    private boolean isMouseInside;
    private String bannerText;
    private double bannerTimer;
    private double zoom;
    private double camX;
    private double camY;
    private double dragX;
    private double dragY;

    /**
     * Creates the game canvas.
     *
     * @param owner the game screen that holds this part
     * @param gameLogic the game logic to show and control
     */
    public GameCanvas(GameScreen owner, GameLogic gameLogic) {
        super(GameMap.WIDTH, GameMap.HEIGHT);
        this.screen = owner;
        this.logic = gameLogic;
        this.bannerText = "";
        this.zoom = 1;
        setOnMouseMoved(e -> updateMouse(e));
        setOnScroll(e -> handleScroll(e));
        setOnMousePressed(e -> {
            dragX = e.getX();
            dragY = e.getY();
        });
        setOnMouseDragged(e -> handleDrag(e));
        setOnMouseExited(e -> isMouseInside = false);
        setOnMouseClicked(e -> handleClick(e));
    }

    private void updateMouse(MouseEvent e) {
        mouseX = camX + e.getX() / zoom;
        mouseY = camY + e.getY() / zoom;
        isMouseInside = true;
    }

    private void handleScroll(ScrollEvent e) {
        double worldX = camX + e.getX() / zoom;
        double worldY = camY + e.getY() / zoom;
        changeZoom(e.getDeltaY());
        camX = worldX - e.getX() / zoom;
        camY = worldY - e.getY() / zoom;
        keepCameraInside();
        mouseX = worldX;
        mouseY = worldY;
    }

    private void changeZoom(double scrollAmount) {
        if (scrollAmount > 0) {
            zoom = zoom * ZOOM_STEP;
        } else if (scrollAmount < 0) {
            zoom = zoom / ZOOM_STEP;
        }
        zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom));
    }

    private void handleDrag(MouseEvent e) {
        camX -= (e.getX() - dragX) / zoom;
        camY -= (e.getY() - dragY) / zoom;
        dragX = e.getX();
        dragY = e.getY();
        keepCameraInside();
        updateMouse(e);
    }

    private void keepCameraInside() {
        double viewWidth = getWidth() / zoom;
        double viewHeight = getHeight() / zoom;
        camX = Math.max(0, Math.min(getWidth() - viewWidth, camX));
        camY = Math.max(0, Math.min(getHeight() - viewHeight, camY));
    }

    private void handleClick(MouseEvent e) {
        if (!e.isStillSincePress()) {
            return;
        }
        updateMouse(e);
        if (e.getButton() == MouseButton.SECONDARY) {
            placingType = null;
            selectedTower = null;
        } else if (!screen.isPaused()) {
            handleLeftClick();
        }
    }

    private void handleLeftClick() {
        if (placingType != null) {
            placeTower();
        } else {
            selectTower();
        }
    }

    private void placeTower() {
        boolean isBought = logic.buyTower(placingType, mouseX, mouseY);
        if (!isBought) {
            SoundManager.play(CLICK_SOUND);
        } else if (logic.getMoney() < placingType.getCost()) {
            placingType = null;
        }
    }

    private void selectTower() {
        selectedTower = logic.getTowerAt(mouseX, mouseY);
        if (selectedTower != null) {
            SoundManager.play(CLICK_SOUND);
        }
    }

    /**
     * Draws one frame of the game.
     */
    public void render() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, getWidth(), getHeight());
        gc.save();
        gc.scale(zoom, zoom);
        gc.translate(-camX, -camY);
        gc.drawImage(SpriteManager.get("map_background"), 0, 0, getWidth(), getHeight());
        if (selectedTower != null) {
            selectedTower.drawRange(gc, Color.GOLD);
        }
        drawEntities(gc);
        drawPlacingPreview(gc);
        gc.restore();
        drawBanner(gc);
    }

    private void drawEntities(GraphicsContext gc) {
        for (Tower t : logic.getTowers()) {
            t.draw(gc);
        }
        for (Enemy e : logic.getEnemies()) {
            e.draw(gc);
        }
        for (Bullet b : logic.getBullets()) {
            b.draw(gc);
        }
        for (Effect f : logic.getEffects()) {
            f.draw(gc);
        }
    }

    private void drawPlacingPreview(GraphicsContext gc) {
        if (placingType == null || !isMouseInside) {
            return;
        }
        Tower ghost = placingType.createTower(mouseX, mouseY);
        boolean isPlaceable = logic.canPlaceTower(mouseX, mouseY) && logic.getMoney() >= placingType.getCost();
        Color color = Color.LIMEGREEN;
        if (!isPlaceable) {
            color = Color.RED;
        }
        ghost.drawRange(gc, color);
        gc.setGlobalAlpha(GHOST_ALPHA);
        ghost.draw(gc);
        gc.setGlobalAlpha(1.0);
    }

    /**
     * Shows a big message in the middle of the screen.
     *
     * @param text the text to show
     */
    public void showBanner(String text) {
        bannerText = text;
        bannerTimer = BANNER_TIME;
    }

    /**
     * Counts down the time of the banner.
     *
     * @param dt seconds passed since the last frame
     */
    public void updateBanner(double dt) {
        if (bannerTimer > 0) {
            bannerTimer -= dt;
        }
    }

    private void drawBanner(GraphicsContext gc) {
        if (bannerTimer <= 0) {
            return;
        }
        double alpha = Math.min(1.0, bannerTimer);
        double centerY = getHeight() / 2;
        gc.setFill(ColorUtils.withAlpha(BANNER_BACK, BANNER_BACK_ALPHA * alpha));
        gc.fillRect(0, centerY - BANNER_TOP, getWidth(), BANNER_HEIGHT);
        gc.setFill(ColorUtils.withAlpha(BANNER_LINE, alpha));
        gc.fillRect(0, centerY - BANNER_TOP, getWidth(), 2);
        gc.fillRect(0, centerY + BANNER_BOTTOM, getWidth(), 2);
        gc.setFont(Font.font(Theme.FONT, FontWeight.BOLD, BANNER_FONT_SIZE));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(ColorUtils.withAlpha(Color.BLACK, alpha));
        gc.fillText(bannerText, getWidth() / 2 + 2, centerY + SHADOW_DROP);
        gc.setFill(ColorUtils.withAlpha(Theme.GOLD, alpha));
        gc.fillText(bannerText, getWidth() / 2, centerY + TEXT_DROP);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    /**
     * Chooses the tower type to build next.
     *
     * @param type the tower type, or null to stop building
     */
    public void setPlacingType(TowerType type) {
        placingType = type;
        selectedTower = null;
    }

    /**
     * Returns the tower type that is being built.
     *
     * @return the tower type, or null
     */
    public TowerType getPlacingType() {
        return placingType;
    }

    /**
     * Returns the tower the player clicked.
     *
     * @return the selected tower, or null
     */
    public Tower getSelectedTower() {
        return selectedTower;
    }

    /**
     * Returns the zoom level.
     *
     * @return the zoom level
     */
    public double getZoom() {
        return zoom;
    }

    /**
     * Removes the tower selection.
     */
    public void clearSelection() {
        selectedTower = null;
    }
}
