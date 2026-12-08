package logic;

import entity.enemy.DarkKnight;
import entity.enemy.DemonBrute;
import entity.enemy.Enemy;
import entity.enemy.InfernoDragon;
import entity.enemy.SkeletonArcher;
import entity.enemy.UndeadSoldier;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WaveManagerTest {
    private int count(ArrayList<Enemy> list, Class<?> type) {
        int n = 0;
        for (Enemy e : list) {
            if (type.isInstance(e)) {
                n++;
            }
        }
        return n;
    }

    @Test
    void testFirstWaveOnlySoldiers() {
        WaveManager manager = new WaveManager();
        ArrayList<Enemy> wave = manager.createWave(1, 0, 0);
        assertEquals(8, wave.size());
        assertEquals(8, count(wave, UndeadSoldier.class));
    }

    @Test
    void testLaterWaveHasMoreTypes() {
        WaveManager manager = new WaveManager();
        ArrayList<Enemy> wave = manager.createWave(5, 0, 0);
        assertEquals(16, count(wave, UndeadSoldier.class));
        assertEquals(10, count(wave, SkeletonArcher.class));
        assertEquals(4, count(wave, DarkKnight.class));
        assertEquals(1, count(wave, DemonBrute.class));
        assertEquals(0, count(wave, InfernoDragon.class));
    }

    @Test
    void testBossOnLastWave() {
        WaveManager manager = new WaveManager();
        ArrayList<Enemy> wave = manager.createWave(WaveManager.MAX_WAVE, 0, 0);
        assertEquals(1, count(wave, InfernoDragon.class));
    }

    @Test
    void testHpGetsStronger() {
        WaveManager manager = new WaveManager();
        Enemy firstWaveSoldier = manager.createWave(1, 0, 0).get(0);
        Enemy thirdWaveSoldier = manager.createWave(3, 0, 0).get(0);
        assertEquals(60, firstWaveSoldier.getMaxHp());
        assertEquals(115, thirdWaveSoldier.getMaxHp());
    }

    @Test
    void testSpawnOneByOne() {
        GameLogic game = new GameLogic();
        WaveManager manager = new WaveManager();
        manager.startNextWave(0, 0);
        assertEquals(1, manager.getCurrentWave());
        assertTrue(manager.isSpawning());
        manager.update(0.01, game);
        assertEquals(1, game.getEnemies().size());
        manager.update(0.1, game);
        assertEquals(1, game.getEnemies().size());
        manager.update(0.7, game);
        assertEquals(2, game.getEnemies().size());
        assertEquals(6, manager.getRemainingToSpawn());
    }

    @Test
    void testCannotStartWhileSpawning() {
        WaveManager manager = new WaveManager();
        manager.startNextWave(0, 0);
        manager.startNextWave(0, 0);
        assertEquals(1, manager.getCurrentWave());
        assertFalse(manager.isLastWave());
    }
}
