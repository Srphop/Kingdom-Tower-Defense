package entity.bullet;

import entity.enemy.UndeadSoldier;
import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class IceShardTest {
    @Test
    void testHitAndSlow() {
        GameLogic game = new GameLogic();
        UndeadSoldier enemy = new UndeadSoldier(100, 100);
        IceShard shard = new IceShard(100, 95, enemy, 8, 0.5);
        shard.update(1.0, game);
        assertEquals(52, enemy.getHp());
        assertTrue(enemy.isSlowed());
        assertEquals(30, enemy.getCurrentSpeed(), 0.001);
    }

    @Test
    void testNoSlowBeforeHit() {
        GameLogic game = new GameLogic();
        UndeadSoldier enemy = new UndeadSoldier(800, 100);
        IceShard shard = new IceShard(100, 100, enemy, 8, 0.5);
        shard.update(0.1, game);
        assertFalse(enemy.isSlowed());
    }
}
