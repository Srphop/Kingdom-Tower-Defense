package entity.bullet;

import entity.enemy.Enemy;
import logic.GameLogic;

/**
 * A fireball that sets the target on fire.
 */
public class Fireball extends Bullet {
    private static final double SPEED = 330;
    private static final double DRAW_SIZE = 24;

    private final double burnDps;
    private final double burnDuration;

    /**
     * Creates a fireball.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param target the enemy to aim at
     * @param damage the damage dealt on hit
     * @param dps the burn damage per second
     * @param burnTime how long the burn lasts in seconds
     */
    public Fireball(double x, double y, Enemy target, int damage, double dps, double burnTime) {
        super(x, y, target, damage, SPEED);
        this.burnDps = dps;
        this.burnDuration = burnTime;
    }

    @Override
    protected void onHit(GameLogic game) {
        if (!getTarget().isDead() && !getTarget().isRemoved()) {
            getTarget().applyBurn(burnDps, burnDuration);
        }
        super.onHit(game);
    }

    @Override
    protected String getImageName() {
        return "bullet_fire";
    }

    @Override
    protected double getDrawSize() {
        return DRAW_SIZE;
    }
}
