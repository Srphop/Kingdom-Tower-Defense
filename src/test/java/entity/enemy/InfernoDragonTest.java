package entity.enemy;

import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InfernoDragonTest {
    @Test
    void testStats() {
        InfernoDragon enemy = new InfernoDragon(0, 0);
        assertEquals(1400, enemy.getHp());
        assertEquals(1400, enemy.getMaxHp());
        assertEquals(30, enemy.getCurrentSpeed(), 0.001);
        assertEquals(150, enemy.getReward());
        assertEquals(10, enemy.getDamageToBase());
        assertEquals(100, enemy.getSize(), 0.001);
    }

    @Test
    void testIsBoss() {
        assertTrue(new InfernoDragon(0, 0).isBoss());
    }

    @Test
    void testSlowLimit() {
        InfernoDragon enemy = new InfernoDragon(0, 0);
        enemy.applySlow(0.3, 2.0);
        assertEquals(30 * 0.75, enemy.getCurrentSpeed(), 0.001);
    }

    @Test
    void testBurnIsHalved() {
        GameLogic game = new GameLogic();
        double[] start = game.getMap().getWaypoints().get(0);
        InfernoDragon enemy = new InfernoDragon(start[0], start[1]);
        enemy.applyBurn(20, 1.0);
        enemy.update(1.0, game);
        assertEquals(1390, enemy.getHp());
    }

    @Test
    void testStunIsHalved() {
        GameLogic game = new GameLogic();
        double[] start = game.getMap().getWaypoints().get(0);
        InfernoDragon enemy = new InfernoDragon(start[0], start[1]);
        enemy.applyStun(1.0);
        enemy.update(0.6, game);
        assertFalse(enemy.isStunned());
    }
}
