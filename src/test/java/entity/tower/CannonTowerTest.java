package entity.tower;

import entity.bullet.CannonBall;
import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CannonTowerTest {
    @Test
    void testName() {
        assertEquals("Cannon Tower", new CannonTower(0, 0).getName());
    }

    @Test
    void testStartStats() {
        CannonTower tower = new CannonTower(0, 0);
        assertEquals(32, tower.getDamage());
        assertEquals(115, tower.getRange(), 0.001);
        assertEquals(55, tower.getSplashRadius(), 0.001);
        assertEquals("Splash radius: 55", tower.getSpecialInfo());
    }

    @Test
    void testShootsCorrectBullet() {
        GameLogic game = new GameLogic();
        CannonTower tower = new CannonTower(300, 300);
        game.addEnemy(new UndeadSoldier(330, 300));
        tower.update(0.01, game);
        assertEquals(1, game.getBullets().size());
        assertTrue(game.getBullets().get(0) instanceof CannonBall);
    }

    @Test
    void testUpgrade() {
        CannonTower tower = new CannonTower(0, 0);
        tower.upgrade();
        assertEquals(2, tower.getLevel());
        assertEquals(50, tower.getDamage());
        assertEquals(67, tower.getSplashRadius(), 0.001);
        assertEquals("Splash radius: 67", tower.getSpecialInfo());
    }

}
