package entity.tower;

import entity.bullet.Fireball;
import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FireTowerTest {
    @Test
    void testName() {
        assertEquals("Fire Tower", new FireTower(0, 0).getName());
    }

    @Test
    void testStartStats() {
        FireTower tower = new FireTower(0, 0);
        assertEquals(6, tower.getDamage());
        assertEquals(110, tower.getRange(), 0.001);
        assertEquals(12, tower.getBurnDps(), 0.001);
        assertEquals(3, tower.getBurnDuration(), 0.001);
    }

    @Test
    void testShootsCorrectBullet() {
        GameLogic game = new GameLogic();
        FireTower tower = new FireTower(300, 300);
        game.addEnemy(new UndeadSoldier(330, 300));
        tower.update(0.01, game);
        assertEquals(1, game.getBullets().size());
        assertTrue(game.getBullets().get(0) instanceof Fireball);
    }

    @Test
    void testUpgrade() {
        FireTower tower = new FireTower(0, 0);
        tower.upgrade();
        assertEquals(2, tower.getLevel());
        assertEquals(22, tower.getBurnDps(), 0.001);
        assertEquals(3.5, tower.getBurnDuration(), 0.001);
        assertEquals("Burn: 22/s for 3.5s", tower.getSpecialInfo());
    }

}
