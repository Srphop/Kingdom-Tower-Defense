package entity.effect;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import utils.ColorUtils;

/**
 * Text that floats up and fades, such as the gold reward.
 */
public class FloatingText extends Effect {
    private static final double LIFE_TIME = 0.9;
    private static final int FONT_SIZE = 15;
    private static final double SHADOW_ALPHA = 0.6;
    private static final double SHADOW_LEFT = 11;
    private static final double TEXT_LEFT = 12;
    private static final double RISE_HEIGHT = 20;

    private final String text;
    private final Color color;

    /**
     * Creates floating text.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @param message the text to show
     * @param textColor the colour of the text
     */
    public FloatingText(double x, double y, String message, Color textColor) {
        super(x, y, LIFE_TIME);
        this.text = message;
        this.color = textColor;
    }

    @Override
    public void draw(GraphicsContext gc) {
        double p = getProgress();
        gc.setFont(Font.font("Arial", FontWeight.BOLD, FONT_SIZE));
        gc.setFill(ColorUtils.withAlpha(Color.BLACK, SHADOW_ALPHA * (1 - p)));
        gc.fillText(text, getX() - SHADOW_LEFT, getY() - RISE_HEIGHT * p + 1);
        gc.setFill(ColorUtils.withAlpha(color, 1 - p));
        gc.fillText(text, getX() - TEXT_LEFT, getY() - RISE_HEIGHT * p);
    }
}
