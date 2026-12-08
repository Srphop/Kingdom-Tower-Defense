package entity.bullet;

import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ArrowTest {
    @Test
    void testHitsTarget() {
        GameLogic game = new GameLogic();
        UndeadSoldier enemy = new UndeadSoldier(100, 100);
        Arrow arrow = new Arrow(100, 80, enemy, 15);
        arrow.update(1.0, game);
        assertTrue(arrow.isRemoved());
        assertEquals(45, enemy.getHp());
    }

    @Test
    void testMovesBeforeHit() {
        GameLogic game = new GameLogic();
        UndeadSoldier enemy = new UndeadSoldier(500, 100);
        Arrow arrow = new Arrow(100, 100, enemy, 15);
        arrow.update(0.1, game);
        assertFalse(arrow.isRemoved());
        assertEquals(142, arrow.getX(), 0.001);
        assertEquals(60, enemy.getHp());
    }

    @Test
    void testNoDamageToDeadTarget() {
        GameLogic game = new GameLogic();
        UndeadSoldier enemy = new UndeadSoldier(100, 100);
        Arrow arrow = new Arrow(100, 90, enemy, 15);
        enemy.takeDamage(1000);
        arrow.update(1.0, game);
        assertTrue(arrow.isRemoved());
        assertEquals(0, enemy.getHp());
    }

    @Test
    void testGetters() {
        UndeadSoldier enemy = new UndeadSoldier(100, 100);
        Arrow arrow = new Arrow(0, 0, enemy, 15);
        assertEquals(15, arrow.getDamage());
        assertEquals(enemy, arrow.getTarget());
    }
}
