package entity.base;

import logic.GameLogic;

/**
 * Something that changes every frame of the game.
 */
public interface Updatable {
    /**
     * Updates this object for one frame.
     *
     * @param dt seconds passed since the last frame
     * @param game the game logic that owns this object
     */
    void update(double dt, GameLogic game);
}
