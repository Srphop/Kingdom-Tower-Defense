package entity.bullet;

import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CannonBallTest {
    @Test
    void testSplashDamage() {
        GameLogic game = new GameLogic();
        UndeadSoldier target = new UndeadSoldier(100, 100);
        UndeadSoldier nearby = new UndeadSoldier(130, 100);
        UndeadSoldier faraway = new UndeadSoldier(300, 100);
        game.addEnemy(target);
        game.addEnemy(nearby);
        game.addEnemy(faraway);
        CannonBall ball = new CannonBall(100, 90, target, 30, 55);
        ball.update(1.0, game);
        assertEquals(30, target.getHp());
        assertEquals(30, nearby.getHp());
        assertEquals(60, faraway.getHp());
    }

    @Test
    void testCreatesExplosion() {
        GameLogic game = new GameLogic();
        UndeadSoldier target = new UndeadSoldier(100, 100);
        game.addEnemy(target);
        CannonBall ball = new CannonBall(100, 90, target, 30, 55);
        ball.update(1.0, game);
        assertTrue(ball.isRemoved());
        assertEquals(1, game.getEffects().size());
    }

    @Test
    void testSplashRadius() {
        CannonBall ball = new CannonBall(0, 0, new UndeadSoldier(0, 0), 30, 55);
        assertEquals(55, ball.getSplashRadius(), 0.001);
    }
}
