package entity.bullet;

import entity.effect.Explosion;
import entity.enemy.Enemy;
import logic.GameLogic;

import java.util.ArrayList;

/**
 * A cannon ball that explodes and damages every enemy in a circle.
 */
public class CannonBall extends Bullet {
    private static final double SPEED = 300;
    private static final double DRAW_SIZE = 18;

    private final double splashRadius;

    /**
     * Creates a cannon ball.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param target the enemy to aim at
     * @param damage the damage dealt on hit
     * @param splash the radius of the explosion
     */
    public CannonBall(double x, double y, Enemy target, int damage, double splash) {
        super(x, y, target, damage, SPEED);
        this.splashRadius = splash;
    }

    @Override
    protected void onHit(GameLogic game) {
        ArrayList<Enemy> enemies = game.getEnemies();
        for (Enemy e : enemies) {
            if (!e.isDead() && e.distanceTo(getX(), getY()) <= splashRadius) {
                game.damageEnemy(e, getDamage());
            }
        }
        game.addEffect(new Explosion(getX(), getY(), splashRadius));
    }

    @Override
    protected String getImageName() {
        return "bullet_cannon";
    }

    @Override
    protected double getDrawSize() {
        return DRAW_SIZE;
    }

    /**
     * Returns the radius of the explosion.
     *
     * @return the splash radius
     */
    public double getSplashRadius() {
        return splashRadius;
    }
}
