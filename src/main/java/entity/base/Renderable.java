package entity.base;

import javafx.scene.canvas.GraphicsContext;

/**
 * Something that can draw itself on the game canvas.
 */
public interface Renderable {
    /**
     * Draws this object.
     *
     * @param gc the graphics context to draw on
     */
    void draw(GraphicsContext gc);
}
