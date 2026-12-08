package entity.enemy;

/**
 * The boss of the last wave. It resists fire, ice and stun.
 */
public class InfernoDragon extends Enemy {
    private static final int HP = 1400;
    private static final double SPEED = 30;
    private static final int REWARD = 150;
    private static final int BASE_DAMAGE = 10;
    private static final double SIZE = 100;
    private static final double MIN_SLOW_FACTOR = 0.75;

    /**
     * Creates the inferno dragon.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     */
    public InfernoDragon(double x, double y) {
        super(x, y, HP, SPEED, REWARD, BASE_DAMAGE, SIZE);
    }

    @Override
    public String getName() {
        return "Inferno Dragon";
    }

    @Override
    protected String getImageName() {
        return "inferno_dragon";
    }

    @Override
    public boolean isBoss() {
        return true;
    }

    @Override
    public void applyBurn(double damagePerSecond, double duration) {
        super.applyBurn(damagePerSecond / 2, duration);
    }

    @Override
    public void applyStun(double duration) {
        super.applyStun(duration / 2);
    }

    @Override
    public void applySlow(double factor, double duration) {
        super.applySlow(Math.max(factor, MIN_SLOW_FACTOR), duration);
    }
}
