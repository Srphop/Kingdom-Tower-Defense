package entity.effect;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LightningEffectTest {
    private ArrayList<double[]> createPoints() {
        ArrayList<double[]> points = new ArrayList<double[]>();
        points.add(new double[]{100, 100});
        points.add(new double[]{160, 120});
        return points;
    }

    @Test
    void testStartsAtFirstPoint() {
        LightningEffect effect = new LightningEffect(createPoints());
        assertEquals(100, effect.getX(), 0.001);
        assertEquals(100, effect.getY(), 0.001);
    }

    @Test
    void testStaysBeforeLifeTime() {
        LightningEffect effect = new LightningEffect(createPoints());
        effect.update(0.45 * 0.5, null);
        assertFalse(effect.isRemoved());
    }

    @Test
    void testRemovedAfterLifeTime() {
        LightningEffect effect = new LightningEffect(createPoints());
        effect.update(0.45 * 0.5, null);
        effect.update(0.45 * 0.6, null);
        assertTrue(effect.isRemoved());
    }
}
