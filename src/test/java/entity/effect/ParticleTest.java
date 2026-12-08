package entity.effect;

import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ParticleTest {
    @Test
    void testMovesWithVelocity() {
        Particle particle = new Particle(10, 20, 30, -40, 1.0, 3, Color.WHITE);
        particle.update(0.5);
        assertEquals(25, particle.getX(), 0.001);
        assertEquals(0, particle.getY(), 0.001);
    }

    @Test
    void testDiesAfterLife() {
        Particle particle = new Particle(0, 0, 0, 0, 1.0, 3, Color.WHITE);
        particle.update(0.6);
        assertFalse(particle.isDead());
        particle.update(0.6);
        assertTrue(particle.isDead());
    }
}
