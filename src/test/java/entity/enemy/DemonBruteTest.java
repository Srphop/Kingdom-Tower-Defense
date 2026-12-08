package entity.enemy;

import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DemonBruteTest {
    @Test
    void testStats() {
        DemonBrute enemy = new DemonBrute(0, 0);
        assertEquals(380, enemy.getHp());
        assertEquals(380, enemy.getMaxHp());
        assertEquals(34, enemy.getCurrentSpeed(), 0.001);
        assertEquals(20, enemy.getReward());
        assertEquals(3, enemy.getDamageToBase());
        assertEquals(66, enemy.getSize(), 0.001);
    }

    @Test
    void testNormalSpeedAboveHalfHp() {
        DemonBrute enemy = new DemonBrute(0, 0);
        enemy.takeDamage(100);
        assertEquals(34, enemy.getCurrentSpeed(), 0.001);
    }

    @Test
    void testRageBelowHalfHp() {
        DemonBrute enemy = new DemonBrute(0, 0);
        enemy.takeDamage(200);
        assertEquals(51, enemy.getCurrentSpeed(), 0.001);
    }
}
