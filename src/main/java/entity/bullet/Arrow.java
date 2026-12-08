package entity.bullet;

import entity.enemy.Enemy;

/**
 * A fast arrow shot by the Archer Tower.
 */
public class Arrow extends Bullet {
    private static final double SPEED = 420;
    private static final double DRAW_SIZE = 24;

    /**
     * Creates an arrow.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param target the enemy to aim at
     * @param damage the damage dealt on hit
     */
    public Arrow(double x, double y, Enemy target, int damage) {
        super(x, y, target, damage, SPEED);
    }

    @Override
    protected String getImageName() {
        return "bullet_arrow";
    }

    @Override
    protected double getDrawSize() {
        return DRAW_SIZE;
    }
}
