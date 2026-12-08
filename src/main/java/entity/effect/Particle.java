package entity.effect;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * A small dot of smoke, snow or fire that moves and fades out.
 */
public class Particle {
    private static final double MIN_SIZE = 0.5;
    private static final double GROW_SIZE = 0.5;

    private double x;
    private double y;
    private final double vx;
    private final double vy;
    private final double maxLife;
    private double life;
    private final double size;
    private final Color color;

    /**
     * Creates a particle.
     *
     * @param startX the starting x position
     * @param startY the starting y position
     * @param speedX the speed to the right in pixels per second
     * @param speedY the speed down in pixels per second
     * @param lifeTime how long the particle lives in seconds
     * @param radius the starting radius
     * @param tint the colour of the particle
     */
    public Particle(double startX, double startY, double speedX, double speedY, double lifeTime, double radius,
            Color tint) {
        this.x = startX;
        this.y = startY;
        this.vx = speedX;
        this.vy = speedY;
        this.life = lifeTime;
        this.maxLife = lifeTime;
        this.size = radius;
        this.color = tint;
    }

    /**
     * Moves the particle and reduces its life.
     *
     * @param dt seconds passed since the last frame
     */
    public void update(double dt) {
        x += vx * dt;
        y += vy * dt;
        life -= dt;
    }

    /**
     * Draws the particle. It gets smaller and more see-through as it dies.
     *
     * @param gc the graphics context to draw on
     */
    public void draw(GraphicsContext gc) {
        double alpha = life / maxLife;
        if (alpha < 0) {
            alpha = 0;
        }
        double r = size * (MIN_SIZE + GROW_SIZE * alpha);
        gc.setFill(Color.color(color.getRed(), color.getGreen(), color.getBlue(), color.getOpacity() * alpha));
        gc.fillOval(x - r, y - r, r * 2, r * 2);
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
     * Checks whether the particle has no life left.
     *
     * @return true if the life is 0 or less
     */
    public boolean isDead() {
        return life <= 0;
    }
}
