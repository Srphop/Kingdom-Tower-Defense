package entity.enemy;

import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SkeletonArcherTest {
    @Test
    void testStats() {
        SkeletonArcher enemy = new SkeletonArcher(0, 0);
        assertEquals(40, enemy.getHp());
        assertEquals(40, enemy.getMaxHp());
        assertEquals(110, enemy.getCurrentSpeed(), 0.001);
        assertEquals(6, enemy.getReward());
        assertEquals(1, enemy.getDamageToBase());
        assertEquals(52, enemy.getSize(), 0.001);
    }

    @Test
    void testFasterThanSoldier() {
        assertTrue(new SkeletonArcher(0, 0).getCurrentSpeed() > new UndeadSoldier(0, 0).getCurrentSpeed());
    }

    @Test
    void testResistsHalfOfSlow() {
        SkeletonArcher enemy = new SkeletonArcher(0, 0);
        enemy.applySlow(0.5, 2.0);
        assertTrue(enemy.isSlowed());
        assertEquals(110 * 0.75, enemy.getCurrentSpeed(), 0.001);
    }
}
