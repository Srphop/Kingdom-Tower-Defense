package entity.enemy;

import logic.GameLogic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DarkKnightTest {
    @Test
    void testStats() {
        DarkKnight enemy = new DarkKnight(0, 0);
        assertEquals(150, enemy.getHp());
        assertEquals(150, enemy.getMaxHp());
        assertEquals(48, enemy.getCurrentSpeed(), 0.001);
        assertEquals(12, enemy.getReward());
        assertEquals(2, enemy.getDamageToBase());
        assertEquals(58, enemy.getSize(), 0.001);
    }

    @Test
    void testArmorBlocksDamage() {
        DarkKnight enemy = new DarkKnight(0, 0);
        enemy.takeDamage(10);
        assertEquals(144, enemy.getHp());
    }

    @Test
    void testArmorAlwaysTakesOneDamage() {
        DarkKnight enemy = new DarkKnight(0, 0);
        enemy.takeDamage(2);
        assertEquals(149, enemy.getHp());
    }

    @Test
    void testBurnIgnoresArmor() {
        GameLogic game = new GameLogic();
        double[] start = game.getMap().getWaypoints().get(0);
        DarkKnight enemy = new DarkKnight(start[0], start[1]);
        enemy.applyBurn(10, 1.0);
        enemy.update(1.0, game);
        assertEquals(140, enemy.getHp());
    }
}
