package entity.effect;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ExplosionTest {
    @Test
    void testStaysBeforeLifeTime() {
        Explosion effect = new Explosion(100, 100, 55);
        effect.update(0.35 * 0.5, null);
        assertFalse(effect.isRemoved());
    }

    @Test
    void testRemovedAfterLifeTime() {
        Explosion effect = new Explosion(100, 100, 55);
        effect.update(0.35 * 0.5, null);
        effect.update(0.35 * 0.6, null);
        assertTrue(effect.isRemoved());
    }
}
