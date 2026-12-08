package utils;

import javafx.scene.image.Image;

import java.util.HashMap;

/**
 * Loads images once and keeps them for later.
 */
public class SpriteManager {
    private static final HashMap<String, Image> IMAGES = new HashMap<String, Image>();

    /**
     * Returns an image from the images folder.
     *
     * @param name the image file name without .png
     * @return the image
     */
    public static Image get(String name) {
        if (!IMAGES.containsKey(name)) {
            String path = ClassLoader.getSystemResource("images/" + name + ".png").toString();
            IMAGES.put(name, new Image(path));
        }
        return IMAGES.get(name);
    }
}
