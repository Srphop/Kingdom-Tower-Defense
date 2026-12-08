package entity.tower;

import entity.bullet.BallistaBolt;
import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BallistaTowerTest {
    @Test
    void testName() {
        assertEquals("Ballista Tower", new BallistaTower(0, 0).getName());
    }

    @Test
    void testStartStats() {
        BallistaTower tower = new BallistaTower(0, 0);
        assertEquals(45, tower.getDamage());
        assertEquals(170, tower.getRange(), 0.001);
        assertEquals("Heavy bolt, long range", tower.getSpecialInfo());
    }

    @Test
    void testShootsCorrectBullet() {
        GameLogic game = new GameLogic();
        BallistaTower tower = new BallistaTower(300, 300);
        game.addEnemy(new UndeadSoldier(330, 300));
        tower.update(0.01, game);
        assertEquals(1, game.getBullets().size());
        assertTrue(game.getBullets().get(0) instanceof BallistaBolt);
    }

    @Test
    void testUpgrade() {
        BallistaTower tower = new BallistaTower(0, 0);
        tower.upgrade();
        assertEquals(2, tower.getLevel());
        assertEquals(75, tower.getDamage());
        assertEquals(185, tower.getRange(), 0.001);
    }

    @Test
    void testLongestRange() {
        assertTrue(new BallistaTower(0, 0).getRange() > new ArcherTower(0, 0).getRange());
    }
}
