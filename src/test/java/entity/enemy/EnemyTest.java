package entity.enemy;

import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EnemyTest {
    private double[] startPoint(GameLogic game) {
        return game.getMap().getWaypoints().get(0);
    }

    @Test
    void testTakeDamage() {
        Enemy enemy = new UndeadSoldier(0, 0);
        enemy.takeDamage(20);
        assertEquals(40, enemy.getHp());
        assertFalse(enemy.isDead());
    }

    @Test
    void testDeadWhenHpZero() {
        Enemy enemy = new UndeadSoldier(0, 0);
        enemy.takeDamage(1000);
        assertEquals(0, enemy.getHp());
        assertTrue(enemy.isDead());
    }

    @Test
    void testNegativeDamageIgnored() {
        Enemy enemy = new UndeadSoldier(0, 0);
        enemy.takeDamage(-10);
        assertEquals(60, enemy.getHp());
    }

    @Test
    void testSlowReducesSpeed() {
        Enemy enemy = new UndeadSoldier(0, 0);
        enemy.applySlow(0.5, 2.0);
        assertTrue(enemy.isSlowed());
        assertEquals(30, enemy.getCurrentSpeed(), 0.001);
    }

    @Test
    void testSlowWearsOff() {
        GameLogic game = new GameLogic();
        double[] start = startPoint(game);
        Enemy enemy = new UndeadSoldier(start[0], start[1]);
        enemy.applySlow(0.5, 1.0);
        enemy.update(1.1, game);
        assertFalse(enemy.isSlowed());
        assertEquals(60, enemy.getCurrentSpeed(), 0.001);
    }

    @Test
    void testBurnDamageOverTime() {
        GameLogic game = new GameLogic();
        double[] start = startPoint(game);
        Enemy enemy = new UndeadSoldier(start[0], start[1]);
        enemy.applyBurn(10, 3.0);
        assertTrue(enemy.isBurning());
        enemy.update(1.0, game);
        assertEquals(50, enemy.getHp());
        enemy.update(1.0, game);
        enemy.update(1.0, game);
        assertEquals(30, enemy.getHp());
        assertFalse(enemy.isBurning());
        enemy.update(1.0, game);
        assertEquals(30, enemy.getHp());
    }

    @Test
    void testStunStopsMovement() {
        GameLogic game = new GameLogic();
        double[] start = startPoint(game);
        Enemy enemy = new UndeadSoldier(start[0], start[1]);
        enemy.applyStun(0.5);
        assertTrue(enemy.isStunned());
        assertEquals(0, enemy.getCurrentSpeed(), 0.001);
        enemy.update(0.4, game);
        assertEquals(start[1], enemy.getY(), 0.001);
        enemy.update(0.2, game);
        enemy.update(1.0, game);
        assertFalse(enemy.isStunned());
        assertTrue(enemy.getY() < start[1]);
    }

    @Test
    void testScaleHp() {
        Enemy enemy = new UndeadSoldier(0, 0);
        enemy.scaleHp(2.0);
        assertEquals(120, enemy.getMaxHp());
        assertEquals(120, enemy.getHp());
    }

    @Test
    void testMovesAlongPath() {
        GameLogic game = new GameLogic();
        double[] start = startPoint(game);
        Enemy enemy = new UndeadSoldier(start[0], start[1]);
        enemy.update(1.0, game);
        assertEquals(60, enemy.getDistanceTravelled(), 0.001);
        assertEquals(start[0], enemy.getX(), 0.001);
        assertEquals(start[1] - 60, enemy.getY(), 0.001);
    }

    @Test
    void testReachesEnd() {
        GameLogic game = new GameLogic();
        double[] start = startPoint(game);
        Enemy enemy = new SkeletonArcher(start[0], start[1]);
        for (int i = 0; i < 400; i++) {
            enemy.update(0.1, game);
        }
        assertTrue(enemy.hasReachedEnd());
    }
}
