package entity.enemy;

/**
 * A strong enemy that runs faster when its health is low.
 */
public class DemonBrute extends Enemy {
    private static final int HP = 380;
    private static final double SPEED = 34;
    private static final int REWARD = 20;
    private static final int BASE_DAMAGE = 3;
    private static final double SIZE = 66;
    private static final double RAGE_SPEED = 1.5;

    /**
     * Creates a demon brute.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     */
    public DemonBrute(double x, double y) {
        super(x, y, HP, SPEED, REWARD, BASE_DAMAGE, SIZE);
    }

    @Override
    public String getName() {
        return "Demon Brute";
    }

    @Override
    protected String getImageName() {
        return "demon_brute";
    }

    @Override
    public double getCurrentSpeed() {
        if (getHp() < getMaxHp() / 2) {
            return super.getCurrentSpeed() * RAGE_SPEED;
        }
        return super.getCurrentSpeed();
    }
}
