package entity.base;

/**
 * Something that can be upgraded with gold.
 */
public interface Upgradable {
    /**
     * Checks whether this object can still be upgraded.
     *
     * @return true if it is below the max level
     */
    boolean canUpgrade();

    /**
     * Returns the gold needed for the next upgrade.
     *
     * @return the upgrade cost
     */
    int getUpgradeCost();

    /**
     * Upgrades this object by one level.
     */
    void upgrade();

    /**
     * Returns the current level.
     *
     * @return the current level
     */
    int getLevel();
}
