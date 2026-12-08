package entity.tower;

import entity.bullet.Bullet;
import entity.bullet.Fireball;
import entity.enemy.Enemy;
import entity.effect.Particle;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;
import utils.ColorUtils;
import utils.SpriteManager;

/**
 * A tower that sets enemies on fire.
 */
public class FireTower extends Tower {
    private static final double[] BOTTOM = {47, 46, 46};
    private static final int COST = 80;
    private static final int DAMAGE = 6;
    private static final double RANGE = 110;
    private static final double FIRE_DELAY = 1.0;
    private static final double START_BURN_DPS = 12;
    private static final double START_BURN_TIME = 3.0;
    private static final double FIREBALL_HEIGHT = 14;
    private static final double UPGRADE_BURN_DPS = 10;
    private static final double UPGRADE_BURN_TIME = 0.5;
    private static final double FLARE_FADE = 2.5;
    private static final double EMBER_RATE = 12;
    private static final double EMBER_SPEED = 40;
    private static final int SHOT_EMBERS = 8;
    private static final double SHOT_EMBER_SPEED = 80;
    private static final double RANDOM_CENTER = 0.5;
    private static final double EMBER_SPREAD = 24;
    private static final double EMBER_RAISE = 14;
    private static final Color EMBER_ORANGE = Color.rgb(255, 140, 40, 0.9);
    private static final Color EMBER_YELLOW = Color.rgb(255, 220, 90, 0.9);
    private static final double YELLOW_CHANCE = 0.5;
    private static final double EMBER_DRIFT = 20;
    private static final double EMBER_EXTRA_SPEED = 30;
    private static final double EMBER_MIN_LIFE = 0.7;
    private static final double EMBER_LIFE_RANGE = 0.5;
    private static final double EMBER_MIN_SIZE = 1.5;
    private static final double EMBER_SIZE_RANGE = 1.5;
    private static final double GLOW_MIN = 0.18;
    private static final double GLOW_FLICKER = 0.1;
    private static final Color OUTER_GLOW_COLOR = Color.rgb(255, 120, 30);
    private static final double OUTER_GLOW_HALF = 26;
    private static final double OUTER_GLOW_RAISE = 8;
    private static final double OUTER_GLOW_WIDTH = 52;
    private static final double OUTER_GLOW_HEIGHT = 44;
    private static final Color INNER_GLOW_COLOR = Color.rgb(255, 210, 100);
    private static final double INNER_GLOW_HALF = 12;
    private static final double INNER_GLOW_WIDTH = 24;
    private static final double INNER_GLOW_HEIGHT = 22;
    private static final double FLICKER_SPEED_A = 9;
    private static final double FLICKER_SIZE_A = 0.06;
    private static final double FLICKER_SPEED_B = 13.7;
    private static final double FLICKER_SIZE_B = 0.04;
    private static final double FLARE_GROW = 0.35;
    private static final double SWAY_SPEED = 7;
    private static final double WIDTH_PULSE = 0.03;
    private static final double ROW_HEIGHT = 3;
    private static final double ROW_DRAW_HEIGHT = 3.6;
    private static final double ROW_PHASE = 0.25;
    private static final double SWAY_DISTANCE = 2.5;
    private double flare;
    private double burnDps;
    private double burnDuration;

    /**
     * Creates a fire tower.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     */
    public FireTower(double x, double y) {
        super(x, y, COST, DAMAGE, RANGE, FIRE_DELAY);
        burnDps = START_BURN_DPS;
        burnDuration = START_BURN_TIME;
    }

    @Override
    public String getName() {
        return "Fire Tower";
    }

    @Override
    public String getSpecialInfo() {
        return "Burn: " + (int) burnDps + "/s for " + burnDuration + "s";
    }

    @Override
    protected String getImageName() {
        return "tower_fire";
    }

    @Override
    protected String getShootSound() {
        return "shoot_fire";
    }

    @Override
    protected Bullet createBullet(Enemy target) {
        return new Fireball(getX(), getY() - FIREBALL_HEIGHT, target, getDamage(), burnDps, burnDuration);
    }

    @Override
    public void upgrade() {
        if (!canUpgrade()) {
            return;
        }
        super.upgrade();
        burnDps += UPGRADE_BURN_DPS;
        burnDuration += UPGRADE_BURN_TIME;
    }

    /**
     * Returns the burn damage per second.
     *
     * @return the burn damage per second
     */
    public double getBurnDps() {
        return burnDps;
    }

    /**
     * Returns how long the burn lasts.
     *
     * @return the burn time in seconds
     */
    public double getBurnDuration() {
        return burnDuration;
    }

    @Override
    protected void updateEffects(double dt) {
        flare = Math.max(0, flare - dt * FLARE_FADE);
        if (Math.random() < dt * EMBER_RATE) {
            addEmber(EMBER_SPEED);
        }
    }

    private void addEmber(double speed) {
        double px = getX() + (Math.random() - RANDOM_CENTER) * EMBER_SPREAD;
        double py = getTopY() + EMBER_RAISE;
        Color color = EMBER_ORANGE;
        if (Math.random() < YELLOW_CHANCE) {
            color = EMBER_YELLOW;
        }
        double vx = (Math.random() - RANDOM_CENTER) * EMBER_DRIFT;
        double vy = -speed - Math.random() * EMBER_EXTRA_SPEED;
        double life = EMBER_MIN_LIFE + Math.random() * EMBER_LIFE_RANGE;
        double size = EMBER_MIN_SIZE + Math.random() * EMBER_SIZE_RANGE;
        addParticle(new Particle(px, py, vx, vy, life, size, color));
    }

    @Override
    protected void onShoot() {
        flare = 1;
        for (int i = 0; i < SHOT_EMBERS; i++) {
            addEmber(SHOT_EMBER_SPEED);
        }
    }

    @Override
    protected void drawEffectsFront(GraphicsContext gc) {
        double flicker = GLOW_MIN + Math.random() * GLOW_FLICKER;
        double topY = getTopY();
        gc.setFill(ColorUtils.withAlpha(OUTER_GLOW_COLOR, flicker));
        gc.fillOval(getX() - OUTER_GLOW_HALF, topY - OUTER_GLOW_RAISE, OUTER_GLOW_WIDTH, OUTER_GLOW_HEIGHT);
        gc.setFill(ColorUtils.withAlpha(INNER_GLOW_COLOR, flicker));
        gc.fillOval(getX() - INNER_GLOW_HALF, topY + 2, INNER_GLOW_WIDTH, INNER_GLOW_HEIGHT);
    }

    @Override
    protected void drawParts(GraphicsContext gc, String name, double width, double height) {
        double bottom = BOTTOM[getLevel() - 1];
        double flicker = 1 + Math.sin(getTime() * FLICKER_SPEED_A) * FLICKER_SIZE_A
                + Math.sin(getTime() * FLICKER_SPEED_B) * FLICKER_SIZE_B + flare * FLARE_GROW;
        gc.save();
        gc.translate(width / 2, bottom);
        gc.scale(1 + Math.sin(getTime() * SWAY_SPEED) * WIDTH_PULSE, flicker);
        gc.translate(-width / 2, -bottom);
        Image flame = SpriteManager.get(name + "_head");
        for (double row = 0; row < bottom; row += ROW_HEIGHT) {
            double t = 1 - row / bottom;
            double sway = Math.sin(getTime() * SWAY_SPEED + row * ROW_PHASE) * SWAY_DISTANCE * t;
            gc.drawImage(flame, 0, row, width, ROW_HEIGHT, sway, row, width, ROW_DRAW_HEIGHT);
        }
        gc.restore();
    }
}
