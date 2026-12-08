package entity.bullet;

import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LightningBoltTest {
    @Test
    void testHitsInstantly() {
        GameLogic game = new GameLogic();
        UndeadSoldier enemy = new UndeadSoldier(400, 100);
        game.addEnemy(enemy);
        LightningBolt bolt = new LightningBolt(100, 100, enemy, 40, 3, 0.6);
        bolt.update(0.01, game);
        assertTrue(bolt.isRemoved());
        assertEquals(20, enemy.getHp());
    }

    @Test
    void testChainsAndStuns() {
        GameLogic game = new GameLogic();
        UndeadSoldier first = new UndeadSoldier(100, 100);
        UndeadSoldier second = new UndeadSoldier(160, 100);
        UndeadSoldier third = new UndeadSoldier(220, 100);
        UndeadSoldier farAway = new UndeadSoldier(500, 100);
        game.addEnemy(first);
        game.addEnemy(second);
        game.addEnemy(third);
        game.addEnemy(farAway);
        LightningBolt bolt = new LightningBolt(100, 90, first, 40, 3, 0.6);
        bolt.update(1.0, game);
        assertEquals(20, first.getHp());
        assertEquals(30, second.getHp());
        assertEquals(38, third.getHp());
        assertEquals(60, farAway.getHp());
        assertTrue(first.isStunned());
        assertTrue(third.isStunned());
        assertFalse(farAway.isStunned());
        assertEquals(1, game.getEffects().size());
    }

    @Test
    void testChainLimit() {
        GameLogic game = new GameLogic();
        UndeadSoldier[] enemies = new UndeadSoldier[5];
        for (int i = 0; i < 5; i++) {
            enemies[i] = new UndeadSoldier(100 + i * 50, 100);
            game.addEnemy(enemies[i]);
        }
        LightningBolt bolt = new LightningBolt(100, 90, enemies[0], 40, 2, 0.6);
        bolt.update(1.0, game);
        assertTrue(enemies[2].getHp() < 60);
        assertEquals(60, enemies[3].getHp());
        assertEquals(60, enemies[4].getHp());
    }
}
