package entity.bullet;

import entity.effect.LightningEffect;
import entity.enemy.Enemy;
import javafx.scene.canvas.GraphicsContext;
import logic.GameLogic;

import java.util.ArrayList;

/**
 * A lightning bolt that jumps from enemy to enemy and stuns each one.
 */
public class LightningBolt extends Bullet {
    /** The furthest distance the lightning can jump to the next enemy. */
    public static final double CHAIN_RANGE = 95;

    private static final double SPEED = 100000;
    private static final double DRAW_SIZE = 12;
    private static final double HIT_POINT_HEIGHT = 0.4;
    private static final double CHAIN_DAMAGE_FALLOFF = 0.75;

    private final int chainCount;
    private final double stunTime;
    private final double startX;
    private final double startY;

    /**
     * Creates a lightning bolt.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param target the enemy to aim at
     * @param damage the damage dealt on hit
     * @param chains how many extra enemies it jumps to
     * @param stunSeconds how long each enemy is stunned
     */
    public LightningBolt(double x, double y, Enemy target, int damage, int chains, double stunSeconds) {
        super(x, y, target, damage, SPEED);
        this.chainCount = chains;
        this.stunTime = stunSeconds;
        this.startX = x;
        this.startY = y;
    }

    @Override
    protected void onHit(GameLogic game) {
        ArrayList<Enemy> hitList = new ArrayList<Enemy>();
        ArrayList<double[]> points = new ArrayList<double[]>();
        points.add(new double[]{startX, startY});

        Enemy current = getTarget();
        double currentDamage = getDamage();
        while (current != null && hitList.size() <= chainCount) {
            hitList.add(current);
            points.add(new double[]{current.getX(), current.getY() - current.getSize() * HIT_POINT_HEIGHT});
            game.damageEnemy(current, (int) currentDamage);
            current.applyStun(stunTime);
            currentDamage = currentDamage * CHAIN_DAMAGE_FALLOFF;
            current = findNext(game.getEnemies(), current, hitList);
        }
        game.addEffect(new LightningEffect(points));
    }

    private Enemy findNext(ArrayList<Enemy> enemies, Enemy from, ArrayList<Enemy> hitList) {
        Enemy best = null;
        double bestDistance = CHAIN_RANGE;
        for (Enemy e : enemies) {
            if (e.isDead() || e.isRemoved() || hitList.contains(e)) {
                continue;
            }
            double d = from.distanceTo(e);
            if (d <= bestDistance) {
                bestDistance = d;
                best = e;
            }
        }
        return best;
    }

    @Override
    public void draw(GraphicsContext gc) {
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
