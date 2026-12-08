package entity.base;

import entity.enemy.UndeadSoldier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EntityTest {
    @Test
    void testPosition() {
        Entity entity = new UndeadSoldier(30, 40);
        assertEquals(30, entity.getX(), 0.001);
        assertEquals(40, entity.getY(), 0.001);
    }

    @Test
    void testDistanceToPoint() {
        Entity entity = new UndeadSoldier(0, 0);
        assertEquals(5, entity.distanceTo(3, 4), 0.001);
    }

    @Test
    void testDistanceToOtherEntity() {
        Entity a = new UndeadSoldier(10, 10);
        Entity b = new UndeadSoldier(16, 18);
        assertEquals(10, a.distanceTo(b), 0.001);
        assertEquals(a.distanceTo(b), b.distanceTo(a), 0.001);
    }

    @Test
    void testRemove() {
        Entity entity = new UndeadSoldier(0, 0);
        assertFalse(entity.isRemoved());
        entity.remove();
        assertTrue(entity.isRemoved());
    }
}
