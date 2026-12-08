package entity.effect;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DeathPuffTest {
    @Test
    void testStaysBeforeLifeTime() {
        DeathPuff effect = new DeathPuff(100, 100, 50);
        effect.update(0.4 * 0.5, null);
        assertFalse(effect.isRemoved());
    }

    @Test
    void testRemovedAfterLifeTime() {
        DeathPuff effect = new DeathPuff(100, 100, 50);
        effect.update(0.4 * 0.5, null);
        effect.update(0.4 * 0.6, null);
        assertTrue(effect.isRemoved());
    }
}
