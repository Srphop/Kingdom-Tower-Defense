package entity.bullet;

import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BallistaBoltTest {
    @Test
    void testFasterThanArrow() {
        GameLogic game = new GameLogic();
        UndeadSoldier enemy = new UndeadSoldier(900, 100);
        BallistaBolt bolt = new BallistaBolt(100, 100, enemy, 45);
        Arrow arrow = new Arrow(100, 100, enemy, 15);
        bolt.update(0.1, game);
        arrow.update(0.1, game);
        assertEquals(152, bolt.getX(), 0.001);
        assertTrue(bolt.getX() > arrow.getX());
    }

    @Test
    void testHeavyDamage() {
        GameLogic game = new GameLogic();
        UndeadSoldier enemy = new UndeadSoldier(100, 100);
        BallistaBolt bolt = new BallistaBolt(100, 90, enemy, 45);
        bolt.update(1.0, game);
        assertTrue(bolt.isRemoved());
        assertEquals(15, enemy.getHp());
        assertFalse(enemy.isDead());
    }
}
