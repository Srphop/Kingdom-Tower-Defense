package entity.tower;

import entity.bullet.IceShard;
import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class IceTowerTest {
    @Test
    void testName() {
        assertEquals("Ice Tower", new IceTower(0, 0).getName());
    }

    @Test
    void testStartStats() {
        IceTower tower = new IceTower(0, 0);
        assertEquals(8, tower.getDamage());
        assertEquals(105, tower.getRange(), 0.001);
        assertEquals(0.5, tower.getSlowFactor(), 0.001);
        assertEquals("Slow: 50% for 2s", tower.getSpecialInfo());
    }

    @Test
    void testShootsCorrectBullet() {
        GameLogic game = new GameLogic();
        IceTower tower = new IceTower(300, 300);
        game.addEnemy(new UndeadSoldier(330, 300));
        tower.update(0.01, game);
        assertEquals(1, game.getBullets().size());
        assertTrue(game.getBullets().get(0) instanceof IceShard);
    }

    @Test
    void testUpgrade() {
        IceTower tower = new IceTower(0, 0);
        tower.upgrade();
        assertEquals(2, tower.getLevel());
        assertEquals(13, tower.getDamage());
        assertEquals(120, tower.getRange(), 0.001);
        assertEquals(0.4, tower.getSlowFactor(), 0.001);
        assertEquals("Slow: 60% for 2s", tower.getSpecialInfo());
    }

}
