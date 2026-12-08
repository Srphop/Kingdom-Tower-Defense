package logic;

import entity.tower.ArcherTower;
import entity.tower.BallistaTower;
import entity.tower.CannonTower;
import entity.tower.FireTower;
import entity.tower.IceTower;
import entity.tower.LightningTower;
import entity.tower.Tower;

/**
 * The six tower types with their price and the wave they unlock after.
 */
public enum TowerType {
    /** The Archer Tower. */
    ARCHER("Archer Tower", 50, "tower_archer", 0),
    /** The Cannon Tower. */
    CANNON("Cannon Tower", 90, "tower_cannon", 1),
    /** The Ballista Tower. */
    BALLISTA("Ballista Tower", 110, "tower_ballista", 2),
    /** The Ice Tower. */
    ICE("Ice Tower", 70, "tower_ice", 3),
    /** The Fire Tower. */
    FIRE("Fire Tower", 80, "tower_fire", 5),
    /** The Lightning Tower. */
    LIGHTNING("Lightning Tower", 160, "tower_lightning", 7);

    private final String displayName;
    private final int cost;
    private final String imageName;
    private final int unlockAfterWave;

    /**
     * Creates a tower type.
     *
     * @param name the name to show
     * @param price the price in gold
     * @param image the start of the image name
     * @param unlockWave the wave that must be cleared first
     */
    TowerType(String name, int price, String image, int unlockWave) {
        this.displayName = name;
        this.cost = price;
        this.imageName = image;
        this.unlockAfterWave = unlockWave;
    }

    /**
     * Creates a tower of this type.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @return the new tower
     */
    public Tower createTower(double x, double y) {
        Tower tower;
        if (this == ARCHER) {
            tower = new ArcherTower(x, y);
        } else if (this == CANNON) {
            tower = new CannonTower(x, y);
        } else if (this == BALLISTA) {
            tower = new BallistaTower(x, y);
        } else if (this == ICE) {
            tower = new IceTower(x, y);
        } else if (this == FIRE) {
            tower = new FireTower(x, y);
        } else {
            tower = new LightningTower(x, y);
        }
        return tower;
    }

    /**
     * Returns the name to show.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the price.
     *
     * @return the price in gold
     */
    public int getCost() {
        return cost;
    }

    /**
     * Returns the image name of the level 1 tower.
     *
     * @return the image name
     */
    public String getImageName() {
        return imageName + "_1";
    }

    /**
     * Returns the wave that must be cleared to unlock this type.
     *
     * @return the wave number
     */
    public int getUnlockAfterWave() {
        return unlockAfterWave;
    }
}
