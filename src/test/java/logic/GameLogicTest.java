package logic;

import entity.enemy.DarkKnight;
import entity.enemy.Enemy;
import entity.enemy.InfernoDragon;
import entity.enemy.UndeadSoldier;
import entity.tower.Tower;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameLogicTest {
    private GameLogic game;

    @BeforeEach
    void setUp() {
        game = new GameLogic();
    }

    @Test
    void testStartValues() {
        assertEquals(GameLogic.START_MONEY, game.getMoney());
        assertEquals(GameLogic.START_LIVES, game.getLives());
        assertEquals(0, game.getWave());
        assertFalse(game.isGameOver());
        assertFalse(game.isVictory());
    }

    @Test
    void testBuyTower() {
        assertTrue(game.buyTower(TowerType.ARCHER, 209, 330));
        assertEquals(GameLogic.START_MONEY - 50, game.getMoney());
        assertNotNull(game.getTowerAt(209, 330));
        assertNotNull(game.getTowerAt(215, 335));
        assertEquals(1, game.getTowers().size());
    }

    @Test
    void testCannotBuildOnPathOrDecoration() {
        assertFalse(game.buyTower(TowerType.ARCHER, 155, 400));
        assertFalse(game.buyTower(TowerType.ARCHER, 500, 50));
        assertEquals(GameLogic.START_MONEY, game.getMoney());
    }

    @Test
    void testCannotBuildOnSameTile() {
        assertTrue(game.buyTower(TowerType.ARCHER, 209, 330));
        assertFalse(game.buyTower(TowerType.ARCHER, 215, 340));
        assertEquals(1, game.getTowers().size());
    }

    @Test
    void testNotEnoughMoney() {
        for (int i = 0; i < 4; i++) {
            assertTrue(game.buyTower(TowerType.ARCHER, 209, 330 + i * 50));
        }
        assertEquals(0, game.getMoney());
        assertFalse(game.buyTower(TowerType.ARCHER, 640, 420));
        assertNull(game.getTowerAt(640, 420));
    }

    private void clearOneWave() {
        game.startNextWave();
        for (int i = 0; i < 5000 && game.isWaveRunning(); i++) {
            game.update(0.05);
            for (Enemy e : game.getEnemies()) {
                game.damageEnemy(e, 999999);
            }
        }
    }

    @Test
    void testOnlyArcherUnlockedAtStart() {
        assertTrue(game.isUnlocked(TowerType.ARCHER));
        assertFalse(game.isUnlocked(TowerType.CANNON));
        assertFalse(game.isUnlocked(TowerType.LIGHTNING));
        assertEquals(1, game.countUnlocked());
        assertFalse(game.buyTower(TowerType.CANNON, 209, 330));
    }

    @Test
    void testTowersUnlockInOrder() {
        clearOneWave();
        assertTrue(game.isUnlocked(TowerType.CANNON));
        assertFalse(game.isUnlocked(TowerType.BALLISTA));
        assertTrue(game.buyTower(TowerType.CANNON, 209, 330));
        clearOneWave();
        assertTrue(game.isUnlocked(TowerType.BALLISTA));
        clearOneWave();
        assertTrue(game.isUnlocked(TowerType.ICE));
        clearOneWave();
        clearOneWave();
        assertTrue(game.isUnlocked(TowerType.FIRE));
        assertFalse(game.isUnlocked(TowerType.LIGHTNING));
        clearOneWave();
        clearOneWave();
        assertTrue(game.isUnlocked(TowerType.LIGHTNING));
        assertEquals(6, game.countUnlocked());
    }

    @Test
    void testUnlockWaitsUntilWaveCleared() {
        game.startNextWave();
        assertEquals(0, game.getWavesCleared());
        assertFalse(game.isUnlocked(TowerType.CANNON));
    }

    @Test
    void testHasBoss() {
        assertFalse(game.hasBoss());
        game.addEnemy(new InfernoDragon(0, 0));
        assertTrue(game.hasBoss());
    }

    @Test
    void testUpgradeTower() {
        game.buyTower(TowerType.ARCHER, 209, 330);
        Tower tower = game.getTowerAt(209, 330);
        int money = game.getMoney();
        assertTrue(game.upgradeTower(tower));
        assertEquals(money - 37, game.getMoney());
        assertEquals(2, tower.getLevel());
    }

    @Test
    void testSellTower() {
        game.buyTower(TowerType.ARCHER, 209, 330);
        Tower tower = game.getTowerAt(209, 330);
        assertTrue(game.sellTower(tower));
        assertEquals(GameLogic.START_MONEY - 50 + 35, game.getMoney());
        assertNull(game.getTowerAt(209, 330));
        assertFalse(game.sellTower(tower));
    }

    @Test
    void testKillEnemyGivesReward() {
        UndeadSoldier soldier = new UndeadSoldier(100, 100);
        game.addEnemy(soldier);
        game.damageEnemy(soldier, 999);
        game.update(0.01);
        assertEquals(GameLogic.START_MONEY + 5, game.getMoney());
        assertEquals(50, game.getScore());
        assertEquals(0, game.getEnemies().size());
    }

    @Test
    void testEnemyReachEndLoseLives() {
        double[] start = game.getMap().getWaypoints().get(0);
        Enemy knight = new DarkKnight(start[0], start[1]);
        game.addEnemy(knight);
        for (int i = 0; i < 2000 && !game.getEnemies().isEmpty(); i++) {
            game.update(0.1);
        }
        assertEquals(GameLogic.START_LIVES - 2, game.getLives());
        assertTrue(game.getEnemies().isEmpty());
    }

    @Test
    void testGameOver() {
        game.loseLives(GameLogic.START_LIVES + 5);
        assertEquals(0, game.getLives());
        assertTrue(game.isGameOver());
        assertFalse(game.startNextWave());
    }

    @Test
    void testStartWave() {
        assertTrue(game.startNextWave());
        assertEquals(1, game.getWave());
        assertTrue(game.isWaveRunning());
        assertFalse(game.startNextWave());
    }

    @Test
    void testWaveClearBonus() {
        game.startNextWave();
        for (int i = 0; i < 2000 && game.isWaveRunning(); i++) {
            game.update(0.05);
            for (Enemy e : game.getEnemies()) {
                game.damageEnemy(e, 999);
            }
        }
        assertFalse(game.isWaveRunning());
        assertEquals(GameLogic.START_MONEY + 8 * 5 + GameLogic.WAVE_BONUS, game.getMoney());
        assertEquals(GameLogic.START_LIVES, game.getLives());
    }

    @Test
    void testVictoryAfterLastWave() {
        for (int wave = 1; wave <= WaveManager.MAX_WAVE; wave++) {
            assertTrue(game.startNextWave());
            for (int i = 0; i < 5000 && game.isWaveRunning(); i++) {
                game.update(0.05);
                for (Enemy e : game.getEnemies()) {
                    game.damageEnemy(e, 999999);
                }
            }
        }
        assertTrue(game.isVictory());
        assertFalse(game.startNextWave());
    }
}
