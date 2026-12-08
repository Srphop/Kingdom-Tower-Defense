package entity.enemy;

/**
 * An enemy with armor that blocks part of every hit.
 */
public class DarkKnight extends Enemy {
    private static final int ARMOR = 4;
    private static final int HP = 150;
    private static final double SPEED = 48;
    private static final int REWARD = 12;
    private static final int BASE_DAMAGE = 2;
    private static final double SIZE = 58;

    /**
     * Creates a dark knight.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     */
    public DarkKnight(double x, double y) {
        super(x, y, HP, SPEED, REWARD, BASE_DAMAGE, SIZE);
    }

    @Override
    public String getName() {
        return "Dark Knight";
    }

    @Override
    protected String getImageName() {
        return "dark_knight";
    }

    @Override
    public void takeDamage(int damage) {
        int reduced = damage - ARMOR;
        if (reduced < 1) {
            reduced = 1;
        }
        super.takeDamage(reduced);
    }
}
