package entity.tower;

import entity.bullet.Bullet;
import entity.bullet.IceShard;
import entity.enemy.Enemy;
import entity.effect.Particle;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import utils.ColorUtils;

/**
 * A tower that slows enemies down.
 */
public class IceTower extends Tower {
    private static final double[][] PIVOT = {{63, 49}, {57, 55}, {66, 52}};
    private static final int COST = 70;
    private static final int DAMAGE = 8;
    private static final double RANGE = 105;
    private static final double FIRE_DELAY = 0.9;
    private static final double START_SLOW = 0.5;
    private static final int PERCENT = 100;
    private static final double SHARD_HEIGHT = 12;
    private static final int UPGRADE_DAMAGE = 5;
    private static final double UPGRADE_RANGE = 15;
    private static final double UPGRADE_SLOW = 0.1;
    private static final double SNOW_RATE = 5;
    private static final double RANDOM_CENTER = 0.5;
    private static final double SNOW_SPREAD = 60;
    private static final double SNOW_HEIGHT = 40;
    private static final double SNOW_DRIFT = 16;
    private static final double SNOW_MIN_FALL = 15;
    private static final double SNOW_FALL_RANGE = 15;
    private static final double SNOW_LIFE = 1.6;
    private static final double SNOW_SIZE_RANGE = 1.5;
    private static final Color SNOW_COLOR = Color.rgb(225, 245, 255, 0.9);
    private static final Color GROUND_GLOW_COLOR = Color.rgb(150, 220, 255);
    private static final double GROUND_GLOW_MIN = 0.15;
    private static final double GROUND_GLOW_PULSE = 0.08;
    private static final double GROUND_GLOW_HALF = 38;
    private static final double GROUND_GLOW_DROP = 8;
    private static final double GROUND_GLOW_WIDTH = 76;
    private static final double GROUND_GLOW_HEIGHT = 26;
    private static final Color CRYSTAL_GLOW_COLOR = Color.rgb(170, 230, 255);
    private static final double CRYSTAL_GLOW_MIN = 0.25;
    private static final double CRYSTAL_GLOW_PULSE = 0.15;
    private static final double CRYSTAL_PULSE_SPEED = 3;
    private static final double CRYSTAL_GLOW_HALF = 16;
    private static final double CRYSTAL_GLOW_RAISE = 6;
    private static final double CRYSTAL_GLOW_SIZE = 32;
    private static final double FLOAT_HEIGHT = 3;
    private static final double RECOIL_LIFT = 5;
    private static final double TILT_SPEED = 1.3;
    private static final double RECOIL_GROW = 0.12;
    private double slowFactor;

    /**
     * Creates an ice tower.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     */
    public IceTower(double x, double y) {
        super(x, y, COST, DAMAGE, RANGE, FIRE_DELAY);
        slowFactor = START_SLOW;
    }

    @Override
    public String getName() {
        return "Ice Tower";
    }

    @Override
    public String getSpecialInfo() {
        return "Slow: " + Math.round((1 - slowFactor) * PERCENT) + "% for 2s";
    }

    @Override
    protected String getImageName() {
        return "tower_ice";
    }

    @Override
    protected String getShootSound() {
        return "shoot_ice";
    }

    @Override
    protected Bullet createBullet(Enemy target) {
        return new IceShard(getX(), getY() - SHARD_HEIGHT, target, getDamage(), slowFactor);
    }

    @Override
    public void upgrade() {
        if (!canUpgrade()) {
            return;
        }
        super.upgrade();
        setDamage(getDamage() + UPGRADE_DAMAGE);
        setRange(getRange() + UPGRADE_RANGE);
        slowFactor -= UPGRADE_SLOW;
    }

    /**
     * Returns how much the enemy speed is kept when slowed.
     *
     * @return the speed multiplier
     */
    public double getSlowFactor() {
        return slowFactor;
    }

    @Override
    protected void updateEffects(double dt) {
        if (Math.random() < dt * SNOW_RATE) {
            double px = getX() + (Math.random() - RANDOM_CENTER) * SNOW_SPREAD;
            double py = getTopY() + Math.random() * SNOW_HEIGHT;
            double vx = (Math.random() - RANDOM_CENTER) * SNOW_DRIFT;
            double vy = SNOW_MIN_FALL + Math.random() * SNOW_FALL_RANGE;
            double size = 2 + Math.random() * SNOW_SIZE_RANGE;
            addParticle(new Particle(px, py, vx, vy, SNOW_LIFE, size, SNOW_COLOR));
        }
    }

    @Override
    protected void drawEffectsBehind(GraphicsContext gc) {
        double glow = GROUND_GLOW_MIN + GROUND_GLOW_PULSE * Math.sin(getTime() * 2);
        gc.setFill(ColorUtils.withAlpha(GROUND_GLOW_COLOR, glow));
        gc.fillOval(getX() - GROUND_GLOW_HALF, getY() + GROUND_GLOW_DROP, GROUND_GLOW_WIDTH, GROUND_GLOW_HEIGHT);
    }

    @Override
    protected void drawEffectsFront(GraphicsContext gc) {
        double glow = CRYSTAL_GLOW_MIN + CRYSTAL_GLOW_PULSE * Math.sin(getTime() * CRYSTAL_PULSE_SPEED);
        double topY = getTopY();
        gc.setFill(ColorUtils.withAlpha(CRYSTAL_GLOW_COLOR, glow));
        gc.fillOval(getX() - CRYSTAL_GLOW_HALF, topY - CRYSTAL_GLOW_RAISE, CRYSTAL_GLOW_SIZE, CRYSTAL_GLOW_SIZE);
    }

    @Override
    protected void drawParts(GraphicsContext gc, String name, double width, double height) {
        double[] p = PIVOT[getLevel() - 1];
        double lift = -(1 + Math.sin(getTime() * 2)) * FLOAT_HEIGHT - getRecoil() * RECOIL_LIFT;
        double tilt = Math.sin(getTime() * TILT_SPEED) * 2;
        double grow = 1 + getRecoil() * RECOIL_GROW;
        drawPart(gc, name + "_head", p[0], p[1], 0, lift, tilt, grow, grow);
    }
}
