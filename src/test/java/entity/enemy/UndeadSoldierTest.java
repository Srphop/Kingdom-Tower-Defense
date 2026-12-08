package entity.enemy;

import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UndeadSoldierTest {
    @Test
    void testStats() {
        UndeadSoldier enemy = new UndeadSoldier(0, 0);
        assertEquals(60, enemy.getHp());
        assertEquals(60, enemy.getMaxHp());
        assertEquals(60, enemy.getCurrentSpeed(), 0.001);
        assertEquals(5, enemy.getReward());
        assertEquals(1, enemy.getDamageToBase());
        assertEquals(54, enemy.getSize(), 0.001);
    }

    @Test
    void testIsNotBoss() {
        assertFalse(new UndeadSoldier(0, 0).isBoss());
    }

    @Test
    void testFullSlow() {
        UndeadSoldier enemy = new UndeadSoldier(0, 0);
        enemy.applySlow(0.5, 2.0);
        assertEquals(30, enemy.getCurrentSpeed(), 0.001);
    }
}
