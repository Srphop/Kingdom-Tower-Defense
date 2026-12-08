package entity.tower;

import entity.bullet.LightningBolt;
import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LightningTowerTest {
    @Test
    void testName() {
        assertEquals("Lightning Tower", new LightningTower(0, 0).getName());
    }

    @Test
    void testStartStats() {
        LightningTower tower = new LightningTower(0, 0);
        assertEquals(40, tower.getDamage());
        assertEquals(140, tower.getRange(), 0.001);
        assertEquals(3, tower.getChainCount());
        assertEquals(0.6, tower.getStunTime(), 0.001);
        assertEquals("Chain x3, stun 0.6s", tower.getSpecialInfo());
    }

    @Test
    void testShootsCorrectBullet() {
        GameLogic game = new GameLogic();
        LightningTower tower = new LightningTower(300, 300);
        game.addEnemy(new UndeadSoldier(330, 300));
        tower.update(0.01, game);
        assertEquals(1, game.getBullets().size());
        assertTrue(game.getBullets().get(0) instanceof LightningBolt);
    }

    @Test
    void testUpgrade() {
        LightningTower tower = new LightningTower(0, 0);
        tower.upgrade();
        assertEquals(2, tower.getLevel());
        assertEquals(55, tower.getDamage());
        assertEquals(4, tower.getChainCount());
        assertEquals(0.8, tower.getStunTime(), 0.001);
        assertEquals("Chain x4, stun 0.8s", tower.getSpecialInfo());
    }

    @Test
    void testMostExpensiveTowerStunsTarget() {
        GameLogic game = new GameLogic();
        LightningTower tower = new LightningTower(300, 300);
        UndeadSoldier enemy = new UndeadSoldier(330, 300);
        game.addEnemy(enemy);
        tower.update(0.01, game);
        game.getBullets().get(0).update(0.01, game);
        assertTrue(enemy.isStunned());
    }
}
