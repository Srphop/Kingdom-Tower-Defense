package entity.effect;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import utils.ColorUtils;

/**
 * A puff of smoke shown when an enemy dies.
 */
public class DeathPuff extends Effect {
    private static final double LIFE_TIME = 0.4;
    private static final Color PUFF_COLOR = Color.rgb(230, 230, 230);
    private static final double PUFF_ALPHA = 0.7;
    private static final int PUFF_COUNT = 6;
    private static final int PUFFS_PER_HALF_TURN = 3;
    private static final double SPREAD = 0.5;
    private static final double PUFF_SIZE = 0.25;
    private static final double SHRINK = 0.5;

    private final double size;

    /**
     * Creates a death puff.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param puffSize the size of the dead enemy
     */
    public DeathPuff(double x, double y, double puffSize) {
        super(x, y, LIFE_TIME);
        this.size = puffSize;
    }

    @Override
    public void draw(GraphicsContext gc) {
        double p = getProgress();
        gc.setFill(ColorUtils.withAlpha(PUFF_COLOR, PUFF_ALPHA * (1 - p)));
        for (int i = 0; i < PUFF_COUNT; i++) {
            double angle = i * Math.PI / PUFFS_PER_HALF_TURN;
            double d = size * SPREAD * p;
            double r = size * PUFF_SIZE * (1 - p * SHRINK);
            gc.fillOval(getX() + Math.cos(angle) * d - r, getY() + Math.sin(angle) * d - r, r * 2, r * 2);
        }
    }
}
