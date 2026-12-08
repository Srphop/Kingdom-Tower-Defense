package entity.enemy;

/**
 * A fast enemy that resists ice.
 */
public class SkeletonArcher extends Enemy {
    private static final int HP = 40;
    private static final double SPEED = 110;
    private static final int REWARD = 6;
    private static final int BASE_DAMAGE = 1;
    private static final double SIZE = 52;

    /**
     * Creates a skeleton archer.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     */
    public SkeletonArcher(double x, double y) {
        super(x, y, HP, SPEED, REWARD, BASE_DAMAGE, SIZE);
    }

    @Override
    public String getName() {
        return "Skeleton Archer";
    }

    @Override
    protected String getImageName() {
        return "skeleton_archer";
    }

    @Override
    public void applySlow(double factor, double duration) {
        super.applySlow((factor + 1.0) / 2.0, duration / 2.0);
    }
}
