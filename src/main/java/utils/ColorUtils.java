package utils;

import javafx.scene.paint.Color;

/**
 * Helper methods for colours.
 */
public class ColorUtils {
    /**
     * Makes a copy of a colour with a new opacity.
     *
     * @param color the colour to copy
     * @param alpha the opacity from 0 to 1
     * @return the new colour
     */
    public static Color withAlpha(Color color, double alpha) {
        return Color.color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
