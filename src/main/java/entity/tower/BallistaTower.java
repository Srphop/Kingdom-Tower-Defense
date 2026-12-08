package entity.tower;

import entity.bullet.BallistaBolt;
import entity.bullet.Bullet;
import entity.enemy.Enemy;
import javafx.scene.canvas.GraphicsContext;
import utils.SpriteManager;

/**
 * A tower with a heavy bolt and a long range.
 */
public class BallistaTower extends Tower {
    private static final double[][] PIVOT = {{64, 58}, {66, 55}, {70, 56}};
    private static final int COST = 110;
    private static final int DAMAGE = 45;
    private static final double RANGE = 170;
    private static final double FIRE_DELAY = 1.3;
    private static final double BOLT_HEIGHT = 20;
    private static final int UPGRADE_DAMAGE = 30;
    private static final double UPGRADE_RANGE = 15;
    private static final double RECOIL_DISTANCE = 6;
    private static final double IDLE_SPEED = 1.4;
    private static final double IDLE_ANGLE = 1.5;
    private static final double RECOIL_SQUEEZE = 0.05;

    /**
     * Creates a ballista tower.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     */
    public BallistaTower(double x, double y) {
        super(x, y, COST, DAMAGE, RANGE, FIRE_DELAY);
    }

    @Override
    public String getName() {
        return "Ballista Tower";
    }

    @Override
    public String getSpecialInfo() {
        return "Heavy bolt, long range";
    }

    @Override
    protected String getImageName() {
        return "tower_ballista";
    }

    @Override
    protected String getShootSound() {
        return "shoot_ballista";
    }

    @Override
    protected Bullet createBullet(Enemy target) {
        return new BallistaBolt(getX(), getY() - BOLT_HEIGHT, target, getDamage());
    }

    @Override
    public void upgrade() {
        if (!canUpgrade()) {
            return;
        }
        super.upgrade();
        setDamage(getDamage() + UPGRADE_DAMAGE);
        setRange(getRange() + UPGRADE_RANGE);
    }

    @Override
    protected boolean canTurn() {
        return true;
    }

    @Override
    protected void drawParts(GraphicsContext gc, String name, double width, double height) {
        gc.save();
        turnToTarget(gc, width);
        double[] p = PIVOT[getLevel() - 1];
        double kick = getRecoil() * RECOIL_DISTANCE;
        double idle = Math.sin(getTime() * IDLE_SPEED) * IDLE_ANGLE;
        double squeeze = 1 - getRecoil() * RECOIL_SQUEEZE;
        drawPart(gc, name + "_head", p[0], p[1], -kick, 0, getAim() + idle, squeeze, 1);
        gc.restore();
        gc.drawImage(SpriteManager.get(name + "_front"), 0, 0);
    }
}
