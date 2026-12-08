package entity.effect;

import entity.base.Entity;
import logic.GameLogic;

/**
 * The parent class of short visual effects. An effect removes itself when its time is over.
 */
public abstract class Effect extends Entity {
    private final double lifeTime;
    private double age;

    /**
     * Creates an effect that lasts for some time.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param duration how long the effect lasts in seconds
     */
    public Effect(double x, double y, double duration) {
        super(x, y);
        this.lifeTime = duration;
        this.age = 0;
    }

    @Override
    public void update(double dt, GameLogic game) {
        age += dt;
        if (age >= lifeTime) {
            remove();
        }
    }

    /**
     * Returns how far the effect has played.
     *
     * @return a number from 0 at the start to 1 at the end
     */
    protected double getProgress() {
        double p = age / lifeTime;
        if (p > 1) {
            p = 1;
        }
        return p;
    }
}
