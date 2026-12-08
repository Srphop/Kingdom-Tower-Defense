package entity.tower;

import entity.enemy.Enemy;
import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TowerTest {
    @Test
    void testStartAtLevelOne() {
        Tower tower = new ArcherTower(100, 150);
        assertEquals(100, tower.getX(), 0.001);
        assertEquals(150, tower.getY(), 0.001);
        assertEquals(1, tower.getLevel());
        assertTrue(tower.canUpgrade());
    }

    @Test
    void testUpgradeCostGrowsWithLevel() {
        Tower tower = new CannonTower(0, 0);
        assertEquals(67, tower.getUpgradeCost());
        tower.upgrade();
        assertEquals(135, tower.getUpgradeCost());
        assertEquals(90 + 67, tower.getTotalSpent());
    }

    @Test
    void testMaxLevel() {
        Tower tower = new CannonTower(0, 0);
        tower.upgrade();
        tower.upgrade();
        assertEquals(Tower.MAX_LEVEL, tower.getLevel());
        assertFalse(tower.canUpgrade());
        int damage = tower.getDamage();
        int spent = tower.getTotalSpent();
        tower.upgrade();
        assertEquals(Tower.MAX_LEVEL, tower.getLevel());
        assertEquals(damage, tower.getDamage());
        assertEquals(spent, tower.getTotalSpent());
    }

    @Test
    void testSellValueIsSeventyPercent() {
        Tower tower = new BallistaTower(0, 0);
        assertEquals(77, tower.getSellValue());
        tower.upgrade();
        assertEquals((110 + 82) * 70 / 100, tower.getSellValue());
    }

    @Test
    void testFindTargetInRange() {
        Tower tower = new ArcherTower(300, 300);
        ArrayList<Enemy> enemies = new ArrayList<Enemy>();
        UndeadSoldier far = new UndeadSoldier(800, 300);
        UndeadSoldier near = new UndeadSoldier(340, 300);
        enemies.add(far);
        enemies.add(near);
        assertSame(near, tower.findTarget(enemies));
    }

    @Test
    void testNoTargetOutOfRange() {
        Tower tower = new ArcherTower(300, 300);
        ArrayList<Enemy> enemies = new ArrayList<Enemy>();
        enemies.add(new UndeadSoldier(600, 300));
        assertNull(tower.findTarget(enemies));
    }

    @Test
    void testIgnoresDeadEnemy() {
        Tower tower = new ArcherTower(300, 300);
        ArrayList<Enemy> enemies = new ArrayList<Enemy>();
        UndeadSoldier dead = new UndeadSoldier(320, 300);
        dead.takeDamage(1000);
        enemies.add(dead);
        assertNull(tower.findTarget(enemies));
    }

    @Test
    void testTargetsEnemyFurthestAlongPath() {
        GameLogic game = new GameLogic();
        double[] start = game.getMap().getWaypoints().get(0);
        UndeadSoldier first = new UndeadSoldier(start[0], start[1]);
        UndeadSoldier second = new UndeadSoldier(start[0], start[1]);
        first.update(1.0, game);
        Tower tower = new BallistaTower(220, 560);
        ArrayList<Enemy> enemies = new ArrayList<Enemy>();
        enemies.add(second);
        enemies.add(first);
        assertSame(first, tower.findTarget(enemies));
    }

    @Test
    void testShootsAndWaitsCooldown() {
        GameLogic game = new GameLogic();
        Tower tower = new ArcherTower(300, 300);
        game.addEnemy(new UndeadSoldier(330, 300));
        tower.update(0.01, game);
        assertEquals(1, game.getBullets().size());
        tower.update(0.01, game);
        assertEquals(1, game.getBullets().size());
        assertTrue(tower.getCooldown() > 0);
    }

    @Test
    void testNoShotWithoutEnemy() {
        GameLogic game = new GameLogic();
        Tower tower = new ArcherTower(300, 300);
        tower.update(0.5, game);
        assertEquals(0, game.getBullets().size());
    }
}
