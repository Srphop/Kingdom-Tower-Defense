package logic;

import entity.enemy.DarkKnight;
import entity.enemy.DemonBrute;
import entity.enemy.Enemy;
import entity.enemy.InfernoDragon;
import entity.enemy.SkeletonArcher;
import entity.enemy.UndeadSoldier;

import java.util.ArrayList;

/**
 * Creates the enemies of each wave and spawns them one by one.
 */
public class WaveManager {
    /** The number of waves in the game. */
    public static final int MAX_WAVE = 10;
    private static final double SPAWN_DELAY = 0.75;
    private static final double HP_GROWTH = 0.4;
    private static final double HP_CURVE = 0.03;
    private static final int BASE_SOLDIERS = 6;
    private static final int ARCHER_WAVE = 2;
    private static final int KNIGHT_WAVE = 3;
    private static final int BRUTE_WAVE = 5;

    private int currentWave;
    private final ArrayList<Enemy> spawnQueue;
    private double spawnTimer;

    /**
     * Creates the wave manager before the first wave.
     */
    public WaveManager() {
        currentWave = 0;
        spawnQueue = new ArrayList<Enemy>();
        spawnTimer = 0;
    }

    /**
     * Starts the next wave at the start of the path.
     *
     * @param startX the starting x position
     * @param startY the starting y position
     */
    public void startNextWave(double startX, double startY) {
        if (currentWave >= MAX_WAVE || isSpawning()) {
            return;
        }
        currentWave++;
        spawnQueue.addAll(createWave(currentWave, startX, startY));
        spawnTimer = 0;
    }

    /**
     * Creates all enemies of a wave. Later waves have more and stronger enemies.
     *
     * @param wave the wave number
     * @param startX the starting x position
     * @param startY the starting y position
     * @return the enemy list
     */
    public ArrayList<Enemy> createWave(int wave, double startX, double startY) {
        ArrayList<Enemy> list = new ArrayList<Enemy>();
        addMonsters(list, wave, startX, startY);
        double hpMultiplier = 1.0 + HP_GROWTH * (wave - 1) + HP_CURVE * (wave - 1) * (wave - 1);
        for (Enemy e : list) {
            e.scaleHp(hpMultiplier);
        }
        return list;
    }

    private void addMonsters(ArrayList<Enemy> list, int wave, double startX, double startY) {
        for (int i = 0; i < BASE_SOLDIERS + wave * 2; i++) {
            list.add(new UndeadSoldier(startX, startY));
        }
        for (int i = 0; i < countArchers(wave); i++) {
            list.add(new SkeletonArcher(startX, startY));
        }
        for (int i = 0; i < countKnights(wave); i++) {
            list.add(new DarkKnight(startX, startY));
        }
        for (int i = 0; i < countBrutes(wave); i++) {
            list.add(new DemonBrute(startX, startY));
        }
        if (wave == MAX_WAVE) {
            list.add(new InfernoDragon(startX, startY));
        }
    }

    private int countArchers(int wave) {
        int count = 0;
        if (wave >= ARCHER_WAVE) {
            count = wave * 2;
        }
        return count;
    }

    private int countKnights(int wave) {
        int count = 0;
        if (wave >= KNIGHT_WAVE) {
            count = wave - 1;
        }
        return count;
    }

    private int countBrutes(int wave) {
        int count = 0;
        if (wave >= BRUTE_WAVE) {
            count = wave - (BRUTE_WAVE - 1);
        }
        return count;
    }

    /**
     * Spawns the next enemy when its time comes.
     *
     * @param dt seconds passed since the last frame
     * @param game the game to add the enemies to
     */
    public void update(double dt, GameLogic game) {
        if (spawnQueue.isEmpty()) {
            return;
        }
        spawnTimer -= dt;
        if (spawnTimer <= 0) {
            Enemy next = spawnQueue.remove(0);
            game.addEnemy(next);
            spawnTimer = SPAWN_DELAY;
        }
    }

    /**
     * Checks whether enemies are still waiting to spawn.
     *
     * @return true if the spawn queue is not empty
     */
    public boolean isSpawning() {
        return !spawnQueue.isEmpty();
    }

    /**
     * Returns the current wave number.
     *
     * @return the wave number
     */
    public int getCurrentWave() {
        return currentWave;
    }

    /**
     * Returns how many enemies are still waiting to spawn.
     *
     * @return the number left
     */
    public int getRemainingToSpawn() {
        return spawnQueue.size();
    }

    /**
     * Checks whether the last wave has started.
     *
     * @return true if it is the last wave
     */
    public boolean isLastWave() {
        return currentWave >= MAX_WAVE;
    }
}
