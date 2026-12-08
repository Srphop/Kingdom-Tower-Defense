package entity.base;

/**
 * The parent class of everything on the map. It keeps the position and whether it was removed.
 */
public abstract class Entity implements Updatable, Renderable {
    private double x;
    private double y;
    private boolean isRemoved;

    /**
     * Creates an entity at a position.
     *
     * @param startX the starting x position
     * @param startY the starting y position
     */
    public Entity(double startX, double startY) {
        this.x = startX;
        this.y = startY;
    }

    /**
     * Returns the distance to another entity.
     *
     * @param other the other entity
     * @return the distance in pixels
     */
    public double distanceTo(Entity other) {
        return distanceTo(other.getX(), other.getY());
    }

    /**
     * Returns the distance to a point.
     *
     * @param px the x position of the point
     * @param py the y position of the point
     * @return the distance in pixels
     */
    public double distanceTo(double px, double py) {
        double dx = px - x;
        double dy = py - y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Returns the x position.
     *
     * @return the x position
     */
    public double getX() {
        return x;
    }

    /**
     * Returns the y position.
     *
     * @return the y position
     */
    public double getY() {
        return y;
    }

    /**
     * Moves this entity to a new position. Only child classes can call this.
     *
     * @param newX the new x position
     * @param newY the new y position
     */
    protected void setPosition(double newX, double newY) {
        x = newX;
        y = newY;
    }

    /**
     * Checks whether this entity was removed from the game.
     *
     * @return true if it was removed
     */
    public boolean isRemoved() {
        return isRemoved;
    }

    /**
     * Marks this entity to be removed at the end of the frame.
     */
    public void remove() {
        isRemoved = true;
    }
}
