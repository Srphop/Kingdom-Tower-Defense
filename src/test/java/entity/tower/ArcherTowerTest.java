package entity.tower;

import entity.bullet.Arrow;
import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ArcherTowerTest {
    @Test
    void testName() {
        assertEquals("Archer Tower", new ArcherTower(0, 0).getName());
    }

    @Test
    void testStartStats() {
        ArcherTower tower = new ArcherTower(0, 0);
        assertEquals(14, tower.getDamage());
        assertEquals(120, tower.getRange(), 0.001);
        assertEquals(0.6, tower.getFireDelay(), 0.001);
        assertEquals("Fast shots, cheap", tower.getSpecialInfo());
    }

    @Test
    void testShootsCorrectBullet() {
        GameLogic game = new GameLogic();
        ArcherTower tower = new ArcherTower(300, 300);
        game.addEnemy(new UndeadSoldier(330, 300));
        tower.update(0.01, game);
        assertEquals(1, game.getBullets().size());
        assertTrue(game.getBullets().get(0) instanceof Arrow);
    }

    @Test
    void testUpgrade() {
        ArcherTower tower = new ArcherTower(0, 0);
        tower.upgrade();
        assertEquals(2, tower.getLevel());
        assertEquals(23, tower.getDamage());
        assertEquals(0.51, tower.getFireDelay(), 0.001);
    }

}
