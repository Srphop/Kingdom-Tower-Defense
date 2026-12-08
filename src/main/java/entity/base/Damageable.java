package entity.base;

/**
 * Something on the map that can take damage and die.
 */
public interface Damageable {
    /**
     * Reduces the health of this object.
     *
     * @param damage the damage to take
     */
    void takeDamage(int damage);

    /**
     * Checks whether this object has no health left.
     *
     * @return true if the health is 0 or less
     */
    boolean isDead();

    /**
     * Returns the current health.
     *
     * @return the current health
     */
    int getHp();

    /**
     * Returns the full health.
     *
     * @return the full health
     */
    int getMaxHp();
}
