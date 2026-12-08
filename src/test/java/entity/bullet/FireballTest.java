package entity.bullet;

import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FireballTest {
    @Test
    void testHitAndBurn() {
        GameLogic game = new GameLogic();
        UndeadSoldier enemy = new UndeadSoldier(100, 100);
        Fireball fireball = new Fireball(100, 95, enemy, 6, 12, 3.0);
        fireball.update(1.0, game);
        assertEquals(54, enemy.getHp());
        assertTrue(enemy.isBurning());
    }

    @Test
    void testBurnKeepsHurting() {
        GameLogic game = new GameLogic();
        double[] start = game.getMap().getWaypoints().get(0);
        UndeadSoldier enemy = new UndeadSoldier(start[0], start[1]);
        Fireball fireball = new Fireball(start[0], start[1] - 5, enemy, 6, 12, 3.0);
        fireball.update(1.0, game);
        enemy.update(1.0, game);
        assertEquals(42, enemy.getHp());
    }

    @Test
    void testNoBurnBeforeHit() {
        GameLogic game = new GameLogic();
        UndeadSoldier enemy = new UndeadSoldier(800, 100);
        Fireball fireball = new Fireball(100, 100, enemy, 6, 12, 3.0);
        fireball.update(0.1, game);
        assertFalse(enemy.isBurning());
    }
}
