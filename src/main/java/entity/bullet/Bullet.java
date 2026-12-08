package entity.bullet;

import entity.base.Entity;
import entity.enemy.Enemy;
import javafx.scene.canvas.GraphicsContext;
import logic.GameLogic;
import utils.SpriteManager;

/**
 * The parent class of every bullet. A bullet flies to its target and calls onHit when it arrives.
 */
public abstract class Bullet extends Entity {
    private final Enemy target;
    private final int damage;
    private final double speed;
    private double targetX;
    private double targetY;
    private double angle;

    /**
     * Creates a bullet that flies to a target.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param targetEnemy the enemy to fly to
     * @param hitDamage the damage dealt on hit
     * @param flySpeed the speed in pixels per second
     */
    public Bullet(double x, double y, Enemy targetEnemy, int hitDamage, double flySpeed) {
        super(x, y);
        this.target = targetEnemy;
        this.damage = hitDamage;
        this.speed = flySpeed;
        this.targetX = targetEnemy.getX();
        this.targetY = targetEnemy.getY();
    }

    /**
     * Returns the image name of this bullet.
     *
     * @return the image name
     */
    protected abstract String getImageName();

    /**
     * Returns the size to draw this bullet.
     *
     * @return the size in pixels
     */
    protected abstract double getDrawSize();

    @Override
    public void update(double dt, GameLogic game) {
        if (!target.isDead() && !target.isRemoved()) {
            targetX = target.getX();
            targetY = target.getY();
        }
        double dx = targetX - getX();
        double dy = targetY - getY();
        double dist = Math.sqrt(dx * dx + dy * dy);
        double step = speed * dt;
        angle = Math.toDegrees(Math.atan2(dy, dx));
        if (dist <= step) {
            setPosition(targetX, targetY);
            onHit(game);
            remove();
        } else {
            setPosition(getX() + dx / dist * step, getY() + dy / dist * step);
        }
    }

    /**
     * Called when the bullet reaches the target. The normal bullet only damages the target.
     *
     * @param game the game logic that owns this object
     */
    protected void onHit(GameLogic game) {
        if (!target.isDead() && !target.isRemoved()) {
            game.damageEnemy(target, damage);
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        double size = getDrawSize();
        gc.save();
        gc.translate(getX(), getY());
        gc.rotate(angle);
        gc.drawImage(SpriteManager.get(getImageName()), -size / 2, -size / 2, size, size);
        gc.restore();
    }

    /**
     * Returns the enemy this bullet flies to.
     *
     * @return the target enemy
     */
    public Enemy getTarget() {
        return target;
    }

    /**
     * Returns the damage of this bullet.
     *
     * @return the damage
     */
    public int getDamage() {
        return damage;
    }
}
