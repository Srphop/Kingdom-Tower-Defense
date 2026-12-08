package entity.tower;

import entity.bullet.Bullet;
import entity.bullet.LightningBolt;
import entity.enemy.Enemy;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import utils.ColorUtils;

/**
 * A tower with chain lightning that stuns enemies.
 */
public class LightningTower extends Tower {
    private static final double[][] PIVOT = {{50, 47}, {52, 55}, {62, 61}};
    private static final int COST = 160;
    private static final int DAMAGE = 40;
    private static final double RANGE = 140;
    private static final double FIRE_DELAY = 1.6;
    private static final int START_CHAINS = 3;
    private static final double START_STUN = 0.6;
    private static final double BOLT_HEIGHT = 30;
    private static final int UPGRADE_DAMAGE = 15;
    private static final double UPGRADE_STUN = 0.2;
    private static final double ROUND_SCALE = 10.0;
    private static final double FLASH_TIME = 0.2;
    private static final double ORB_RAISE = 10;
    private static final Color ORB_COLOR = Color.rgb(190, 120, 255);
    private static final double ORB_GLOW_MIN = 0.25;
    private static final double ORB_GLOW_PULSE = 0.15;
    private static final double ORB_PULSE_SPEED = 4;
    private static final double FLASH_GLOW = 0.7;
    private static final double ORB_RADIUS = 20;
    private static final double ORB_SIZE = 40;
    private static final double SPARK_CHANCE = 0.35;
    private static final Color SPARK_COLOR = Color.rgb(235, 210, 255, 0.9);
    private static final double SPARK_LINE_WIDTH = 1.5;
    private static final double SPARK_MIN_LENGTH = 14;
    private static final double SPARK_LENGTH_RANGE = 14;
    private static final double SPARK_BEND = 0.5;
    private static final double RANDOM_CENTER = 0.5;
    private static final double SPARK_JITTER = 8;
    private static final double FLOAT_SPEED = 2.4;
    private static final double FLOAT_HEIGHT = 3;
    private static final double RECOIL_LIFT = 8;
    private static final double SPIN_SPEED = 2.2;
    private static final double MIN_SPIN = 0.15;
    private static final double RECOIL_GROW = 0.12;
    private int chainCount;
    private double stunTime;
    private double flashTimer;

    /**
     * Creates a lightning tower.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     */
    public LightningTower(double x, double y) {
        super(x, y, COST, DAMAGE, RANGE, FIRE_DELAY);
        chainCount = START_CHAINS;
        stunTime = START_STUN;
    }

    @Override
    public String getName() {
        return "Lightning Tower";
    }

    @Override
    public String getSpecialInfo() {
        return "Chain x" + chainCount + ", stun " + stunTime + "s";
    }

    @Override
    protected String getImageName() {
        return "tower_lightning";
    }

    @Override
    protected String getShootSound() {
        return "shoot_lightning";
    }

    @Override
    protected Bullet createBullet(Enemy target) {
        return new LightningBolt(getX(), getY() - BOLT_HEIGHT, target, getDamage(), chainCount, stunTime);
    }

    @Override
    public void upgrade() {
        if (!canUpgrade()) {
            return;
        }
        super.upgrade();
        setDamage(getDamage() + UPGRADE_DAMAGE);
        chainCount += 1;
        stunTime = Math.round((stunTime + UPGRADE_STUN) * ROUND_SCALE) / ROUND_SCALE;
    }

    /**
     * Returns how many extra enemies the lightning jumps to.
     *
     * @return the chain count
     */
    public int getChainCount() {
        return chainCount;
    }

    /**
     * Returns how long each enemy is stunned.
     *
     * @return the stun time in seconds
     */
    public double getStunTime() {
        return stunTime;
    }

    @Override
    protected void onShoot() {
        flashTimer = FLASH_TIME;
    }

    @Override
    protected void updateEffects(double dt) {
        if (flashTimer > 0) {
            flashTimer -= dt;
        }
    }

    @Override
    protected void drawEffectsFront(GraphicsContext gc) {
        double topY = getTopY() + ORB_RAISE;
        double glow = ORB_GLOW_MIN + ORB_GLOW_PULSE * Math.sin(getTime() * ORB_PULSE_SPEED);
        if (flashTimer > 0) {
            glow = FLASH_GLOW;
        }
        gc.setFill(ColorUtils.withAlpha(ORB_COLOR, glow));
        gc.fillOval(getX() - ORB_RADIUS, topY - ORB_RADIUS, ORB_SIZE, ORB_SIZE);
        if (Math.random() < SPARK_CHANCE || flashTimer > 0) {
            gc.setStroke(SPARK_COLOR);
            gc.setLineWidth(SPARK_LINE_WIDTH);
            double angle = Math.random() * Math.PI * 2;
            double length = SPARK_MIN_LENGTH + Math.random() * SPARK_LENGTH_RANGE;
            double midX = getX() + Math.cos(angle) * length * SPARK_BEND + randomJitter();
            double midY = topY + Math.sin(angle) * length * SPARK_BEND + randomJitter();
            gc.strokeLine(getX(), topY, midX, midY);
            gc.strokeLine(midX, midY, getX() + Math.cos(angle) * length, topY + Math.sin(angle) * length);
            gc.setLineWidth(1);
        }
    }

    private double randomJitter() {
        return (Math.random() - RANDOM_CENTER) * SPARK_JITTER;
    }

    @Override
    protected void drawParts(GraphicsContext gc, String name, double width, double height) {
        double[] p = PIVOT[getLevel() - 1];
        double lift = -(1 + Math.sin(getTime() * FLOAT_SPEED)) * FLOAT_HEIGHT - getRecoil() * RECOIL_LIFT;
        double spin = Math.cos(getTime() * SPIN_SPEED);
        if (Math.abs(spin) < MIN_SPIN) {
            spin = MIN_SPIN;
        }
        double grow = 1 + getRecoil() * RECOIL_GROW;
        drawPart(gc, name + "_head", p[0], p[1], 0, lift, 0, spin * grow, grow);
    }
}
