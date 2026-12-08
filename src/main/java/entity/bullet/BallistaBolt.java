package entity.bullet;

import entity.enemy.Enemy;

/**
 * A heavy bolt shot by the Ballista Tower.
 */
public class BallistaBolt extends Bullet {
    private static final double SPEED = 520;
    private static final double DRAW_SIZE = 36;

    /**
     * Creates a ballista bolt.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param target the enemy to aim at
     * @param damage the damage dealt on hit
     */
    public BallistaBolt(double x, double y, Enemy target, int damage) {
        super(x, y, target, damage, SPEED);
    }

    @Override
    protected String getImageName() {
        return "bullet_bolt";
    }

    @Override
    protected double getDrawSize() {
        return DRAW_SIZE;
    }
}
