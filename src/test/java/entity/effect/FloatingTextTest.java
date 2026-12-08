package entity.effect;

import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FloatingTextTest {
    @Test
    void testStaysBeforeLifeTime() {
        FloatingText effect = new FloatingText(100, 100, "+5", Color.GOLD);
        effect.update(0.9 * 0.5, null);
        assertFalse(effect.isRemoved());
    }

    @Test
    void testRemovedAfterLifeTime() {
        FloatingText effect = new FloatingText(100, 100, "+5", Color.GOLD);
        effect.update(0.9 * 0.5, null);
        effect.update(0.9 * 0.6, null);
        assertTrue(effect.isRemoved());
    }
}
