package entity.bullet;

import entity.enemy.Enemy;
import logic.GameLogic;

/**
 * An ice shard that slows the target down.
 */
public class IceShard extends Bullet {
    private static final double SPEED = 360;
    private static final double DRAW_SIZE = 22;
    private static final double SLOW_TIME = 2.0;

    private final double slowFactor;

    /**
     * Creates an ice shard.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param target the enemy to aim at
     * @param damage the damage dealt on hit
     * @param slow the speed multiplier while slowed
     */
    public IceShard(double x, double y, Enemy target, int damage, double slow) {
        super(x, y, target, damage, SPEED);
        this.slowFactor = slow;
    }

    @Override
    protected void onHit(GameLogic game) {
        if (!getTarget().isDead() && !getTarget().isRemoved()) {
            getTarget().applySlow(slowFactor, SLOW_TIME);
        }
        super.onHit(game);
    }

    @Override
    protected String getImageName() {
        return "bullet_ice";
    }

    @Override
    protected double getDrawSize() {
        return DRAW_SIZE;
    }
}
