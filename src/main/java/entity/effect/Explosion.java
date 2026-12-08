package entity.effect;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import utils.ColorUtils;

/**
 * An explosion shown when a cannon ball hits.
 */
public class Explosion extends Effect {
    private static final double LIFE_TIME = 0.35;
    private static final double START_SIZE = 0.3;
    private static final double GROW_SIZE = 0.7;
    private static final Color FIRE_COLOR = Color.rgb(255, 160, 40);
    private static final double FIRE_ALPHA = 0.55;
    private static final Color CORE_COLOR = Color.rgb(255, 240, 150);
    private static final double CORE_ALPHA = 0.8;
    private static final double CORE_OFFSET = 0.5;

    private final double radius;

    /**
     * Creates an explosion.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param blastRadius the radius of the explosion
     */
    public Explosion(double x, double y, double blastRadius) {
        super(x, y, LIFE_TIME);
        this.radius = blastRadius;
    }

    @Override
    public void draw(GraphicsContext gc) {
        double p = getProgress();
        double r = radius * (START_SIZE + GROW_SIZE * p);
        gc.setFill(ColorUtils.withAlpha(FIRE_COLOR, FIRE_ALPHA * (1 - p)));
        gc.fillOval(getX() - r, getY() - r, r * 2, r * 2);
        gc.setFill(ColorUtils.withAlpha(CORE_COLOR, CORE_ALPHA * (1 - p)));
        gc.fillOval(getX() - r * CORE_OFFSET, getY() - r * CORE_OFFSET, r, r);
    }
}
