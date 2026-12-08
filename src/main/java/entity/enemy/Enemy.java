package entity.enemy;

import entity.base.Damageable;
import entity.base.Entity;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import logic.GameLogic;
import utils.SpriteManager;

import java.util.ArrayList;

/**
 * The parent class of every enemy. An enemy walks along the path and can be slowed, burned and stunned.
 */
public abstract class Enemy extends Entity implements Damageable {
    /** The number of frames in one walk animation. */
    public static final int WALK_FRAMES = 8;

    private static final String FRONT = "front";
    private static final double PIXELS_PER_WALK_FRAME = 7.0;
    private static final double TURN_DURATION = 0.25;
    private static final double HIT_FLASH_TIME = 0.1;

    private static final double FEET_OFFSET = 0.3;
    private static final Color SHADOW_COLOR = Color.rgb(0, 0, 0, 0.35);
    private static final double SHADOW_LEFT = 0.3;
    private static final double SHADOW_TOP = 0.07;
    private static final double SHADOW_WIDTH = 0.6;
    private static final double SHADOW_HEIGHT = 0.16;

    private static final Color SLOW_COLOR = Color.rgb(120, 200, 255, 0.3);
    private static final double SLOW_LEFT = 0.35;
    private static final double SLOW_TOP = 0.1;
    private static final double SLOW_WIDTH = 0.7;
    private static final double SLOW_HEIGHT = 0.9;

    private static final Color HIT_COLOR = Color.rgb(255, 255, 255, 0.35);
    private static final double HIT_LEFT = 0.3;
    private static final double HIT_TOP = 0.15;
    private static final double HIT_WIDTH = 0.6;
    private static final double HIT_HEIGHT = 0.8;

    private static final double TURN_SQUEEZE_MIN = 0.85;
    private static final double TURN_SQUEEZE_RANGE = 0.15;

    private static final Color STUN_AURA_COLOR = Color.rgb(170, 110, 255, 0.25);
    private static final Color STUN_SPARK_COLOR = Color.rgb(230, 200, 255, 0.9);
    private static final double STUN_AURA_LEFT = 0.4;
    private static final double STUN_AURA_WIDTH = 0.8;
    private static final double STUN_LINE_WIDTH = 1.5;
    private static final int STUN_SPARKS = 4;
    private static final double STUN_SPIN_SPEED = 9;
    private static final double STUN_BLINK_SPEED = 20;
    private static final double STUN_ORBIT_X = 0.3;
    private static final double STUN_ORBIT_Y = 0.35;
    private static final double STUN_ORBIT_CENTER = 0.5;
    private static final double ZIGZAG_HEIGHT = 5;
    private static final double ZIGZAG_STEP = 4;
    private static final double ZIGZAG_WIDTH = 8;

    private static final double FLAME_OFFSET = 0.2;
    private static final Color BURN_AURA_COLOR = Color.rgb(255, 120, 30, 0.25);
    private static final Color FLAME_OUTER_COLOR = Color.rgb(255, 90, 20, 0.85);
    private static final Color FLAME_INNER_COLOR = Color.rgb(255, 220, 80, 0.9);
    private static final int FLAME_COUNT = 3;
    private static final double FLAME_SPACING = 0.25;
    private static final double FLAME_TOP = 0.35;
    private static final double FLAME_FLICKER_SPEED = 20;
    private static final double FLAME_FLICKER_HEIGHT = 3;
    private static final double OUTER_FLAME_HALF_WIDTH = 4;
    private static final double OUTER_FLAME_WIDTH = 8;
    private static final double OUTER_FLAME_HEIGHT = 12;
    private static final double INNER_FLAME_DROP = 4;
    private static final double INNER_FLAME_WIDTH = 4;
    private static final double INNER_FLAME_HEIGHT = 7;

    private static final double HP_BAR_GAP = 8;
    private static final double HP_BAR_WIDTH = 0.8;
    private static final double HP_BAR_HEIGHT = 5;
    private static final Color HP_BAR_BACK = Color.rgb(40, 0, 0, 0.8);
    private static final double HP_HIGH = 0.5;
    private static final double HP_LOW = 0.25;

    private int maxHp;
    private int hp;
    private final double baseSpeed;
    private final int reward;
    private final int damageToBase;
    private final double size;
    private int waypointIndex;
    private double distanceTravelled;
    private double slowTimer;
    private double slowFactor;
    private double stunTimer;
    private double burnTimer;
    private double burnDps;
    private double burnDamageStore;
    private double animTime;
    private double walkCycle;
    private double hitFlash;
    private String facing;
    private String previousFacing;
    private double turnProgress;
    private boolean hasReachedEnd;

    /**
     * Creates an enemy with its stats.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param startHp the starting health
     * @param speed the walking speed in pixels per second
     * @param gold the gold given when it dies
     * @param baseDamage the lives lost when it reaches the castle
     * @param spriteSize the size of the image
     */
    public Enemy(double x, double y, int startHp, double speed, int gold, int baseDamage, double spriteSize) {
        super(x, y);
        this.maxHp = startHp;
        this.hp = startHp;
        this.baseSpeed = speed;
        this.reward = gold;
        this.damageToBase = baseDamage;
        this.size = spriteSize;
        this.waypointIndex = 1;
        this.slowFactor = 1.0;
        this.facing = FRONT;
        this.previousFacing = FRONT;
        this.turnProgress = 1.0;
    }

    /**
     * Returns the name of this enemy.
     *
     * @return the enemy name
     */
    public abstract String getName();

    /**
     * Returns the image name of this enemy.
     *
     * @return the image name
     */
    protected abstract String getImageName();

    @Override
    public void update(double dt, GameLogic game) {
        animTime += dt;
        walkCycle += dt * getCurrentSpeed() / PIXELS_PER_WALK_FRAME;
        turnProgress = Math.min(1, turnProgress + dt / TURN_DURATION);
        updateTimers(dt);
        updateBurn(dt);
        moveAlongPath(dt, game.getMap().getWaypoints());
    }

    private void updateTimers(double dt) {
        if (hitFlash > 0) {
            hitFlash -= dt;
        }
        if (slowTimer > 0) {
            slowTimer -= dt;
            if (slowTimer <= 0) {
                slowFactor = 1.0;
            }
        }
        if (stunTimer > 0) {
            stunTimer -= dt;
        }
    }

    private void updateBurn(double dt) {
        if (burnTimer <= 0) {
            return;
        }
        double time = Math.min(dt, burnTimer);
        burnTimer -= dt;
        burnDamageStore += burnDps * time;
        int damage = (int) burnDamageStore;
        if (damage > 0) {
            burnDamageStore -= damage;
            hp -= damage;
            if (hp < 0) {
                hp = 0;
            }
        }
        if (burnTimer <= 0) {
            burnDps = 0;
        }
    }

    /**
     * Sets the enemy on fire. A stronger or longer burn replaces the old one.
     *
     * @param damagePerSecond the burn damage per second
     * @param duration how long the effect lasts in seconds
     */
    public void applyBurn(double damagePerSecond, double duration) {
        if (damagePerSecond > burnDps) {
            burnDps = damagePerSecond;
        }
        if (duration > burnTimer) {
            burnTimer = duration;
        }
    }

    /**
     * Stops the enemy from moving for some time.
     *
     * @param duration how long the effect lasts in seconds
     */
    public void applyStun(double duration) {
        if (duration > stunTimer) {
            stunTimer = duration;
        }
    }

    /**
     * Checks whether the enemy is stunned.
     *
     * @return true if it is stunned
     */
    public boolean isStunned() {
        return stunTimer > 0;
    }

    /**
     * Checks whether the enemy is on fire.
     *
     * @return true if it is burning
     */
    public boolean isBurning() {
        return burnTimer > 0;
    }

    /**
     * Checks whether this enemy is a boss. Normal enemies are not.
     *
     * @return true if it is a boss
     */
    public boolean isBoss() {
        return false;
    }

    private void moveAlongPath(double dt, ArrayList<double[]> waypoints) {
        double step = getCurrentSpeed() * dt;
        while (step > 0 && waypointIndex < waypoints.size()) {
            step = moveTowards(waypoints.get(waypointIndex), step);
        }
        if (waypointIndex >= waypoints.size()) {
            hasReachedEnd = true;
        }
    }

    private double moveTowards(double[] target, double step) {
        double dx = target[0] - getX();
        double dy = target[1] - getY();
        double dist = Math.sqrt(dx * dx + dy * dy);
        updateFacing(dx, dy);
        double stepLeft = 0;
        if (dist <= step) {
            setPosition(target[0], target[1]);
            distanceTravelled += dist;
            waypointIndex++;
            stepLeft = step - dist;
        } else {
            setPosition(getX() + dx / dist * step, getY() + dy / dist * step);
            distanceTravelled += step;
        }
        return stepLeft;
    }

    private void updateFacing(double dx, double dy) {
        String newFacing;
        if (Math.abs(dx) > Math.abs(dy)) {
            if (dx < 0) {
                newFacing = "left";
            } else {
                newFacing = "right";
            }
        } else {
            newFacing = FRONT;
        }
        if (!newFacing.equals(facing)) {
            previousFacing = facing;
            facing = newFacing;
            turnProgress = 0;
        }
    }

    @Override
    public void takeDamage(int damage) {
        hp -= Math.max(0, damage);
        if (hp < 0) {
            hp = 0;
        }
        hitFlash = HIT_FLASH_TIME;
    }

    /**
     * Slows the enemy down for some time.
     *
     * @param factor the speed multiplier, for example 0.5 for half speed
     * @param duration how long the effect lasts in seconds
     */
    public void applySlow(double factor, double duration) {
        if (factor < slowFactor || slowTimer <= 0) {
            slowFactor = factor;
        }
        if (duration > slowTimer) {
            slowTimer = duration;
        }
    }

    /**
     * Multiplies the health of the enemy for harder waves.
     *
     * @param multiplier the health multiplier
     */
    public void scaleHp(double multiplier) {
        maxHp = (int) Math.round(maxHp * multiplier);
        hp = maxHp;
    }

    /**
     * Returns the walking speed after slow and stun.
     *
     * @return the speed in pixels per second
     */
    public double getCurrentSpeed() {
        if (isStunned()) {
            return 0;
        }
        return baseSpeed * slowFactor;
    }

    @Override
    public void draw(GraphicsContext gc) {
        double feetY = getY() + size * FEET_OFFSET;
        int frame = ((int) walkCycle) % WALK_FRAMES;
        gc.setFill(SHADOW_COLOR);
        gc.fillOval(getX() - size * SHADOW_LEFT, feetY - size * SHADOW_TOP, size * SHADOW_WIDTH, size * SHADOW_HEIGHT);
        if (turnProgress < 1) {
            drawFrame(gc, previousFacing, frame, feetY, 1 - turnProgress);
            drawFrame(gc, facing, frame, feetY, turnProgress);
        } else {
            drawFrame(gc, facing, frame, feetY, 1.0);
        }
        drawStatus(gc, feetY - size);
    }

    private void drawStatus(GraphicsContext gc, double top) {
        if (isSlowed()) {
            gc.setFill(SLOW_COLOR);
            gc.fillOval(getX() - size * SLOW_LEFT, top + size * SLOW_TOP, size * SLOW_WIDTH, size * SLOW_HEIGHT);
        }
        if (isBurning()) {
            drawFlames(gc, top + size * FLAME_OFFSET);
        }
        if (hitFlash > 0) {
            gc.setFill(HIT_COLOR);
            gc.fillOval(getX() - size * HIT_LEFT, top + size * HIT_TOP, size * HIT_WIDTH, size * HIT_HEIGHT);
        }
        if (isStunned()) {
            drawStun(gc, top);
        }
        drawHpBar(gc, top - HP_BAR_GAP);
    }

    private void drawFrame(GraphicsContext gc, String direction, int frame, double feetY, double alpha) {
        Image sheet = SpriteManager.get(getImageName() + "_walk_" + direction);
        double frameWidth = sheet.getWidth() / WALK_FRAMES;
        double squeeze = 1.0;
        if (turnProgress < 1) {
            squeeze = TURN_SQUEEZE_MIN + TURN_SQUEEZE_RANGE * Math.abs(turnProgress * 2 - 1);
        }
        double height = size;
        double width = size * frameWidth / sheet.getHeight();
        gc.save();
        gc.setGlobalAlpha(alpha);
        gc.translate(getX(), feetY);
        gc.scale(squeeze, 1);
        gc.drawImage(sheet, frame * frameWidth, 0, frameWidth, sheet.getHeight(), -width / 2, -height, width, height);
        gc.restore();
    }

    private void drawStun(GraphicsContext gc, double top) {
        gc.setFill(STUN_AURA_COLOR);
        gc.fillOval(getX() - size * STUN_AURA_LEFT, top, size * STUN_AURA_WIDTH, size);
        gc.setStroke(STUN_SPARK_COLOR);
        gc.setLineWidth(STUN_LINE_WIDTH);
        for (int i = 0; i < STUN_SPARKS; i++) {
            double angle = animTime * STUN_SPIN_SPEED + i * Math.PI / 2;
            double sx = getX() + Math.cos(angle) * size * STUN_ORBIT_X;
            double sy = top + size * STUN_ORBIT_CENTER + Math.sin(angle) * size * STUN_ORBIT_Y;
            double jump = ZIGZAG_HEIGHT;
            if ((int) (animTime * STUN_BLINK_SPEED + i) % 2 == 0) {
                jump = -ZIGZAG_HEIGHT;
            }
            gc.strokeLine(sx, sy, sx + ZIGZAG_STEP, sy + jump);
            gc.strokeLine(sx + ZIGZAG_STEP, sy + jump, sx + ZIGZAG_WIDTH, sy);
        }
        gc.setLineWidth(1);
    }

    private void drawFlames(GraphicsContext gc, double top) {
        gc.setFill(BURN_AURA_COLOR);
        gc.fillOval(getX() - size / 2, top, size, size);
        for (int i = 0; i < FLAME_COUNT; i++) {
            double fx = getX() - size * FLAME_SPACING + i * size * FLAME_SPACING;
            double flicker = Math.sin(animTime * FLAME_FLICKER_SPEED + i * 2) * FLAME_FLICKER_HEIGHT;
            double fy = top + size * FLAME_TOP + flicker;
            gc.setFill(FLAME_OUTER_COLOR);
            gc.fillOval(fx - OUTER_FLAME_HALF_WIDTH, fy, OUTER_FLAME_WIDTH, OUTER_FLAME_HEIGHT);
            gc.setFill(FLAME_INNER_COLOR);
            gc.fillOval(fx - 2, fy + INNER_FLAME_DROP, INNER_FLAME_WIDTH, INNER_FLAME_HEIGHT);
        }
    }

    private void drawHpBar(GraphicsContext gc, double barY) {
        double width = size * HP_BAR_WIDTH;
        double left = getX() - width / 2;
        gc.setFill(HP_BAR_BACK);
        gc.fillRect(left, barY, width, HP_BAR_HEIGHT);
        double ratio = (double) hp / maxHp;
        if (ratio > HP_HIGH) {
            gc.setFill(Color.LIMEGREEN);
        } else if (ratio > HP_LOW) {
            gc.setFill(Color.ORANGE);
        } else {
            gc.setFill(Color.RED);
        }
        gc.fillRect(left, barY, width * ratio, HP_BAR_HEIGHT);
    }

    /**
     * Checks whether the enemy is slowed.
     *
     * @return true if it is slowed
     */
    public boolean isSlowed() {
        return slowTimer > 0 && slowFactor < 1.0;
    }

    @Override
    public boolean isDead() {
        return hp <= 0;
    }

    @Override
    public int getHp() {
        return hp;
    }

    @Override
    public int getMaxHp() {
        return maxHp;
    }

    /**
     * Returns the gold given when this enemy dies.
     *
     * @return the gold reward
     */
    public int getReward() {
        return reward;
    }

    /**
     * Returns the lives lost when this enemy reaches the castle.
     *
     * @return the lives lost
     */
    public int getDamageToBase() {
        return damageToBase;
    }

    /**
     * Returns how far the enemy has walked.
     *
     * @return the distance in pixels
     */
    public double getDistanceTravelled() {
        return distanceTravelled;
    }

    /**
     * Checks whether the enemy reached the castle.
     *
     * @return true if it reached the end of the path
     */
    public boolean hasReachedEnd() {
        return hasReachedEnd;
    }

    /**
     * Returns the size of the enemy image.
     *
     * @return the size in pixels
     */
    public double getSize() {
        return size;
    }
}
