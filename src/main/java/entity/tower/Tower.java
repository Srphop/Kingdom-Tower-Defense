package entity.tower;

import entity.base.Entity;
import entity.base.Upgradable;
import entity.bullet.Bullet;
import entity.effect.Particle;
import entity.enemy.Enemy;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import logic.GameLogic;
import utils.ColorUtils;
import utils.SoundManager;
import utils.SpriteManager;

import java.util.ArrayList;

/**
 * The parent class of every tower. A tower finds the enemy that walked the furthest in its range and shoots it.
 */
public abstract class Tower extends Entity implements Upgradable {
    /** The highest level a tower can reach. */
    public static final int MAX_LEVEL = 3;

    private static final double RECOIL_TIME = 0.12;
    private static final double MIN_TURN_SCALE = 0.12;
    private static final double TURN_SPEED = 4;
    private static final double AIM_STRENGTH = 0.35;
    private static final double MAX_AIM_UP = 12;
    private static final double MAX_AIM_DOWN = 18;
    private static final double AIM_SPEED = 6;
    private static final int BASE_DRAW_HEIGHT = 62;
    private static final int HEIGHT_PER_LEVEL = 6;
    private static final int GROUND_OFFSET = 24;
    private static final int UPGRADE_COST_MULTIPLY = 3;
    private static final int UPGRADE_COST_DIVIDE = 4;
    private static final int SELL_PERCENT = 70;
    private static final int FULL_PERCENT = 100;
    private static final int STAR_START = 16;
    private static final int STAR_GAP = 12;
    private static final int STAR_HALF = 4;
    private static final int STAR_TOP = 18;
    private static final int STAR_SIZE = 9;
    private static final Color STAR_BORDER = Color.rgb(90, 40, 10);
    private static final double RANGE_FILL_ALPHA = 0.18;

    private final int baseCost;
    private final ArrayList<Particle> particles;
    private int damage;
    private double range;
    private double fireDelay;
    private double cooldown;
    private int level;
    private int totalSpent;
    private double recoil;
    private double turn;
    private double aim;
    private double time;

    /**
     * Creates a tower with its stats.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param cost the price of the tower
     * @param startDamage the damage at level 1
     * @param startRange the range at level 1
     * @param startDelay the time between shots at level 1
     */
    public Tower(double x, double y, int cost, int startDamage, double startRange, double startDelay) {
        super(x, y);
        this.baseCost = cost;
        this.damage = startDamage;
        this.range = startRange;
        this.fireDelay = startDelay;
        this.level = 1;
        this.totalSpent = cost;
        this.cooldown = 0;
        this.turn = 1;
        this.particles = new ArrayList<Particle>();
    }

    /**
     * Returns the name of this tower.
     *
     * @return the tower name
     */
    public abstract String getName();

    /**
     * Returns the start of the image names of this tower.
     *
     * @return the image name
     */
    protected abstract String getImageName();

    /**
     * Returns the sound played when this tower shoots.
     *
     * @return the sound name
     */
    protected abstract String getShootSound();

    /**
     * Creates the bullet this tower shoots.
     *
     * @param target the enemy to aim at
     * @return the new bullet
     */
    protected abstract Bullet createBullet(Enemy target);

    @Override
    public void update(double dt, GameLogic game) {
        if (cooldown > 0) {
            cooldown -= dt;
        }
        if (recoil > 0) {
            recoil -= dt;
        }
        time += dt;
        Enemy target = findTarget(game.getEnemies());
        if (target != null && canTurn()) {
            turnTowards(target, dt);
        }
        aimAt(target, dt);
        if (target != null && cooldown <= 0) {
            shoot(target, game);
        }
        updateEffects(dt);
        updateParticles(dt);
    }

    private void shoot(Enemy target, GameLogic game) {
        game.addBullet(createBullet(target));
        SoundManager.play(getShootSound());
        cooldown = fireDelay;
        recoil = RECOIL_TIME;
        onShoot();
    }

    private void updateParticles(double dt) {
        for (int i = particles.size() - 1; i >= 0; i--) {
            particles.get(i).update(dt);
            if (particles.get(i).isDead()) {
                particles.remove(i);
            }
        }
    }

    private void turnTowards(Enemy target, double dt) {
        double wanted = 1;
        if (target.getX() < getX()) {
            wanted = -1;
        }
        double step = dt * TURN_SPEED;
        if (turn < wanted) {
            turn = Math.min(wanted, turn + step);
        } else if (turn > wanted) {
            turn = Math.max(wanted, turn - step);
        }
    }

    private void aimAt(Enemy target, double dt) {
        double wanted = 0;
        if (target != null) {
            double dx = Math.abs(target.getX() - getX());
            double dy = target.getY() - getY();
            wanted = Math.toDegrees(Math.atan2(dy, dx + 1)) * AIM_STRENGTH;
            wanted = Math.max(-MAX_AIM_UP, Math.min(MAX_AIM_DOWN, wanted));
        }
        aim += (wanted - aim) * Math.min(1, dt * AIM_SPEED);
    }

    /**
     * Checks whether the head of this tower turns to the target. Most towers do not.
     *
     * @return true if it turns
     */
    protected boolean canTurn() {
        return false;
    }

    /**
     * Returns how much the head is turned to the left or right.
     *
     * @return a number from -1 to 1
     */
    protected double getTurn() {
        double scale = turn;
        if (Math.abs(turn) < MIN_TURN_SCALE) {
            scale = MIN_TURN_SCALE * getFacing();
        }
        return scale;
    }

    /**
     * Returns the angle the head aims up or down.
     *
     * @return the angle in degrees
     */
    protected double getAim() {
        return aim;
    }

    /**
     * Returns how strong the recoil is right after a shot.
     *
     * @return a number from 0 to 1
     */
    protected double getRecoil() {
        if (recoil <= 0) {
            return 0;
        }
        return recoil / RECOIL_TIME;
    }

    /**
     * Draws the moving parts of this tower on top of the base image.
     *
     * @param gc the graphics context to draw on
     * @param name the image name of the part
     * @param width the width of the tower image
     * @param height the height of the tower image
     */
    protected abstract void drawParts(GraphicsContext gc, String name, double width, double height);

    /**
     * Draws one part image moved, turned and scaled around a pivot point.
     *
     * @param gc the graphics context to draw on
     * @param name the image name of the part
     * @param pivotX the x position the part turns around
     * @param pivotY the y position the part turns around
     * @param moveX how far to move the part to the right
     * @param moveY how far to move the part down
     * @param angle the angle to turn the part in degrees
     * @param scaleX the horizontal scale
     * @param scaleY the vertical scale
     */
    protected void drawPart(GraphicsContext gc, String name, double pivotX, double pivotY,
            double moveX, double moveY, double angle, double scaleX, double scaleY) {
        Image part = SpriteManager.get(name);
        gc.save();
        gc.translate(pivotX + moveX, pivotY + moveY);
        gc.rotate(angle);
        gc.scale(scaleX, scaleY);
        gc.drawImage(part, -pivotX, -pivotY);
        gc.restore();
    }

    /**
     * Flips the drawing so the head looks left or right at the target.
     *
     * @param gc the graphics context to draw on
     * @param width the width of the tower image
     */
    protected void turnToTarget(GraphicsContext gc, double width) {
        gc.translate(width / 2, 0);
        gc.scale(getTurn(), 1);
        gc.translate(-width / 2, 0);
    }

    /**
     * Called right after the tower shoots. Child classes add effects here.
     */
    protected void onShoot() {
    }

    /**
     * Updates extra effects of the tower every frame.
     *
     * @param dt seconds passed since the last frame
     */
    protected void updateEffects(double dt) {
    }

    /**
     * Draws effects behind the tower.
     *
     * @param gc the graphics context to draw on
     */
    protected void drawEffectsBehind(GraphicsContext gc) {
    }

    /**
     * Draws effects in front of the tower.
     *
     * @param gc the graphics context to draw on
     */
    protected void drawEffectsFront(GraphicsContext gc) {
    }

    /**
     * Returns the height to draw the tower. It grows with the level.
     *
     * @return the height in pixels
     */
    protected double getDrawHeight() {
        return BASE_DRAW_HEIGHT + level * HEIGHT_PER_LEVEL;
    }

    /**
     * Returns the y position of the top of the tower.
     *
     * @return the top y position
     */
    protected double getTopY() {
        return getY() - getDrawHeight() + GROUND_OFFSET;
    }

    /**
     * Returns which side the tower looks at.
     *
     * @return -1 for left and 1 for right
     */
    protected int getFacing() {
        if (turn < 0) {
            return -1;
        }
        return 1;
    }

    /**
     * Finds the enemy in range that walked the furthest.
     *
     * @param enemies the enemies to choose from
     * @return the target, or null if no enemy is in range
     */
    public Enemy findTarget(ArrayList<Enemy> enemies) {
        Enemy best = null;
        for (Enemy e : enemies) {
            if (e.isDead() || distanceTo(e) > range) {
                continue;
            }
            if (best == null || e.getDistanceTravelled() > best.getDistanceTravelled()) {
                best = e;
            }
        }
        return best;
    }

    @Override
    public boolean canUpgrade() {
        return level < MAX_LEVEL;
    }

    @Override
    public int getUpgradeCost() {
        return baseCost * level * UPGRADE_COST_MULTIPLY / UPGRADE_COST_DIVIDE;
    }

    @Override
    public void upgrade() {
        if (!canUpgrade()) {
            return;
        }
        totalSpent += getUpgradeCost();
        level++;
    }

    /**
     * Returns the gold given back when the tower is sold.
     *
     * @return 70 percent of the gold spent
     */
    public int getSellValue() {
        return totalSpent * SELL_PERCENT / FULL_PERCENT;
    }

    @Override
    public void draw(GraphicsContext gc) {
        String name = getImageName() + "_" + level;
        Image img = SpriteManager.get(name + "_base");
        double height = getDrawHeight();
        double scale = height / img.getHeight();
        drawEffectsBehind(gc);
        gc.save();
        gc.translate(getX() - img.getWidth() * scale / 2, getY() + GROUND_OFFSET - height);
        gc.scale(scale, scale);
        gc.drawImage(img, 0, 0);
        drawParts(gc, name, img.getWidth(), img.getHeight());
        gc.restore();
        drawEffectsFront(gc);
        for (Particle p : particles) {
            p.draw(gc);
        }
        drawStars(gc);
    }

    private void drawStars(GraphicsContext gc) {
        for (int i = 0; i < level; i++) {
            double starX = getX() - STAR_START + i * STAR_GAP;
            gc.setFill(Color.GOLD);
            gc.fillOval(starX - STAR_HALF, getY() + STAR_TOP, STAR_SIZE, STAR_SIZE);
            gc.setStroke(STAR_BORDER);
            gc.strokeOval(starX - STAR_HALF, getY() + STAR_TOP, STAR_SIZE, STAR_SIZE);
        }
    }

    /**
     * Returns a short text about the special ability of this tower.
     *
     * @return the special info
     */
    public abstract String getSpecialInfo();

    /**
     * Draws the range circle of the tower.
     *
     * @param gc the graphics context to draw on
     * @param color the colour of the circle
     */
    public void drawRange(GraphicsContext gc, Color color) {
        gc.setFill(ColorUtils.withAlpha(color, RANGE_FILL_ALPHA));
        gc.fillOval(getX() - range, getY() - range, range * 2, range * 2);
        gc.setStroke(color);
        gc.strokeOval(getX() - range, getY() - range, range * 2, range * 2);
    }

    /**
     * Returns the time since the tower was built. It is used for animation.
     *
     * @return the time in seconds
     */
    protected double getTime() {
        return time;
    }

    /**
     * Adds a particle to this tower.
     *
     * @param particle the particle to add
     */
    protected void addParticle(Particle particle) {
        particles.add(particle);
    }

    /**
     * Returns the damage of this tower.
     *
     * @return the damage
     */
    public int getDamage() {
        return damage;
    }

    /**
     * Changes the damage. Only child classes can call this when they upgrade.
     *
     * @param newDamage the new damage
     */
    protected void setDamage(int newDamage) {
        damage = newDamage;
    }

    /**
     * Changes the range. Only child classes can call this when they upgrade.
     *
     * @param newRange the new range
     */
    protected void setRange(double newRange) {
        range = newRange;
    }

    /**
     * Changes the time between shots. Only child classes can call this when they upgrade.
     *
     * @param newDelay the new time between shots
     */
    protected void setFireDelay(double newDelay) {
        fireDelay = newDelay;
    }

    /**
     * Returns the range of this tower.
     *
     * @return the range in pixels
     */
    public double getRange() {
        return range;
    }

    /**
     * Returns the time between shots.
     *
     * @return the delay in seconds
     */
    public double getFireDelay() {
        return fireDelay;
    }

    /**
     * Returns the time left before the next shot.
     *
     * @return the cooldown in seconds
     */
    public double getCooldown() {
        return cooldown;
    }

    @Override
    public int getLevel() {
        return level;
    }

    /**
     * Returns all the gold spent on this tower.
     *
     * @return the gold spent
     */
    public int getTotalSpent() {
        return totalSpent;
    }
}
