package entity.tower;

import entity.bullet.Arrow;
import entity.bullet.Bullet;
import entity.enemy.Enemy;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import utils.SpriteManager;

/**
 * A cheap tower that shoots fast arrows.
 */
public class ArcherTower extends Tower {
    private static final double[][] FLAG = {{50, 96}, {58, 104}, {66, 114}};
    private static final double[][] MEN = {{61, 79}, {40, 77, 80, 77}, {46, 75, 90, 75}};
    private static final int COST = 50;
    private static final int DAMAGE = 14;
    private static final double RANGE = 120;
    private static final double FIRE_DELAY = 0.6;
    private static final double ARROW_HEIGHT = 12;
    private static final int UPGRADE_DAMAGE = 9;
    private static final double UPGRADE_SPEED = 0.85;
    private static final double FLAG_START_OFFSET = 6;
    private static final double FLAG_WAVE_SPEED = 6;
    private static final double FLAG_WAVE_LENGTH = 5;
    private static final double FLAG_WAVE_HEIGHT = 3;
    private static final double STRIP_WIDTH = 3;
    private static final double FLAG_HEIGHT = 40;
    private static final double BOB_SPEED = 3;
    private static final double BOB_OFFSET = 1.7;
    private static final double BOB_HEIGHT = 1.2;
    private static final double PULL_DISTANCE = 3;

    /**
     * Creates an archer tower.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     */
    public ArcherTower(double x, double y) {
        super(x, y, COST, DAMAGE, RANGE, FIRE_DELAY);
    }

    @Override
    public String getName() {
        return "Archer Tower";
    }

    @Override
    public String getSpecialInfo() {
        return "Fast shots, cheap";
    }

    @Override
    protected String getImageName() {
        return "tower_archer";
    }

    @Override
    protected String getShootSound() {
        return "shoot_archer";
    }

    @Override
    protected Bullet createBullet(Enemy target) {
        return new Arrow(getX(), getY() - ARROW_HEIGHT, target, getDamage());
    }

    @Override
    public void upgrade() {
        if (!canUpgrade()) {
            return;
        }
        super.upgrade();
        setDamage(getDamage() + UPGRADE_DAMAGE);
        setFireDelay(getFireDelay() * UPGRADE_SPEED);
    }

    @Override
    protected boolean canTurn() {
        return true;
    }

    @Override
    protected void drawParts(GraphicsContext gc, String name, double width, double height) {
        double[] f = FLAG[getLevel() - 1];
        Image flag = SpriteManager.get(name + "_flag");
        for (double sx = f[0] - FLAG_START_OFFSET; sx <= f[1]; sx += 2) {
            double t = Math.max(0, (sx - f[0]) / (f[1] - f[0]));
            double wave = Math.sin(getTime() * FLAG_WAVE_SPEED - t * FLAG_WAVE_LENGTH) * FLAG_WAVE_HEIGHT * t;
            gc.drawImage(flag, sx, 0, STRIP_WIDTH, FLAG_HEIGHT, sx, wave, STRIP_WIDTH, FLAG_HEIGHT);
        }
        double[] m = MEN[getLevel() - 1];
        for (int i = 0; i < m.length / 2; i++) {
            double bob = Math.sin(getTime() * BOB_SPEED + i * BOB_OFFSET) * BOB_HEIGHT;
            double pull = getRecoil() * PULL_DISTANCE * getTurn();
            drawPart(gc, name + "_man" + (i + 1), m[i * 2], m[i * 2 + 1], -pull, bob, 0, getTurn(), 1);
        }
    }
}
