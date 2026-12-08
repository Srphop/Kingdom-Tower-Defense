package entity.enemy;

/**
 * The normal enemy with no special ability.
 */
public class UndeadSoldier extends Enemy {
    private static final int HP = 60;
    private static final double SPEED = 60;
    private static final int REWARD = 5;
    private static final int BASE_DAMAGE = 1;
    private static final double SIZE = 54;

    /**
     * Creates an undead soldier.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     */
    public UndeadSoldier(double x, double y) {
        super(x, y, HP, SPEED, REWARD, BASE_DAMAGE, SIZE);
    }

    @Override
    public String getName() {
        return "Undead Soldier";
    }

    @Override
    protected String getImageName() {
        return "undead_soldier";
    }
}
