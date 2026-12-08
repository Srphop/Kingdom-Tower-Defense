package entity.tower;

import entity.bullet.Bullet;
import entity.bullet.CannonBall;
import entity.enemy.Enemy;
import entity.effect.Particle;
import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;
import utils.SpriteManager;

/**
 * A tower that shoots cannon balls with splash damage.
 */
public class CannonTower extends Tower {
    private static final double[][] PIVOT = {{60, 45}, {56, 49}, {61, 41}};
    private static final int COST = 90;
    private static final int DAMAGE = 32;
    private static final double RANGE = 115;
    private static final double FIRE_DELAY = 1.4;
    private static final double START_SPLASH = 55;
    private static final double MUZZLE_HEIGHT = 10;
    private static final int UPGRADE_DAMAGE = 18;
    private static final double UPGRADE_SPLASH = 12;
    private static final int BARREL_LENGTH = 30;
    private static final double MUZZLE_DROP = 16;
    private static final int SMOKE_COUNT = 6;
    private static final double SMOKE_MIN_SPEED = 15;
    private static final double SMOKE_SPEED_RANGE = 25;
    private static final double SMOKE_MIN_LIFE = 0.6;
    private static final double SMOKE_LIFE_RANGE = 0.5;
    private static final double SMOKE_MIN_SIZE = 5;
    private static final double SMOKE_SIZE_RANGE = 4;
    private static final Color SMOKE_COLOR = Color.rgb(170, 170, 170, 0.7);
    private static final double FLASH_LIFE = 0.12;
    private static final double FLASH_SIZE = 12;
    private static final Color FLASH_COLOR = Color.rgb(255, 200, 80, 0.9);
    private static final double RECOIL_DISTANCE = 8;
    private static final double RECOIL_DROP = 0.45;
    private double splashRadius;

    /**
     * Creates a cannon tower.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     */
    public CannonTower(double x, double y) {
        super(x, y, COST, DAMAGE, RANGE, FIRE_DELAY);
        splashRadius = START_SPLASH;
    }

    @Override
    public String getName() {
        return "Cannon Tower";
    }

    @Override
    public String getSpecialInfo() {
        return "Splash radius: " + (int) splashRadius;
    }

    @Override
    protected String getImageName() {
        return "tower_cannon";
    }

    @Override
    protected String getShootSound() {
        return "shoot_cannon";
    }

    @Override
    protected Bullet createBullet(Enemy target) {
        return new CannonBall(getX(), getY() - MUZZLE_HEIGHT, target, getDamage(), splashRadius);
    }

    @Override
    public void upgrade() {
        if (!canUpgrade()) {
            return;
        }
        super.upgrade();
        setDamage(getDamage() + UPGRADE_DAMAGE);
        splashRadius += UPGRADE_SPLASH;
    }

    /**
     * Returns the radius of the explosion.
     *
     * @return the splash radius
     */
    public double getSplashRadius() {
        return splashRadius;
    }

    @Override
    protected boolean canTurn() {
        return true;
    }

    @Override
    protected void onShoot() {
        double tipX = getX() + getFacing() * BARREL_LENGTH;
        double tipY = getTopY() + MUZZLE_DROP;
        for (int i = 0; i < SMOKE_COUNT; i++) {
            double vx = getFacing() * (SMOKE_MIN_SPEED + Math.random() * SMOKE_SPEED_RANGE);
            double vy = -SMOKE_MIN_SPEED - Math.random() * SMOKE_SPEED_RANGE;
            double life = SMOKE_MIN_LIFE + Math.random() * SMOKE_LIFE_RANGE;
            double size = SMOKE_MIN_SIZE + Math.random() * SMOKE_SIZE_RANGE;
            addParticle(new Particle(tipX, tipY, vx, vy, life, size, SMOKE_COLOR));
        }
        addParticle(new Particle(tipX, tipY, 0, 0, FLASH_LIFE, FLASH_SIZE, FLASH_COLOR));
    }

    @Override
    protected void drawParts(GraphicsContext gc, String name, double width, double height) {
        gc.save();
        turnToTarget(gc, width);
        double[] p = PIVOT[getLevel() - 1];
        double kick = getRecoil() * RECOIL_DISTANCE;
        drawPart(gc, name + "_head", p[0], p[1], -kick, kick * RECOIL_DROP, getAim(), 1, 1);
        gc.restore();
        gc.drawImage(SpriteManager.get(name + "_front"), 0, 0);
    }
}
