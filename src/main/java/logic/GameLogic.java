package logic;

import entity.bullet.Bullet;
import entity.effect.DeathPuff;
import entity.effect.Effect;
import entity.effect.FloatingText;
import entity.enemy.Enemy;
import entity.tower.Tower;
import javafx.scene.paint.Color;
import utils.SoundManager;

import java.util.ArrayList;

/**
 * Keeps the whole game state and the rules. It has no screen code, so it can be tested with JUnit.
 */
public class GameLogic {
    /** The gold at the start of the game. */
    public static final int START_MONEY = 200;
    /** The lives at the start of the game. */
    public static final int START_LIVES = 20;
    /** The gold given after clearing a wave. */
    public static final int WAVE_BONUS = 40;

    private static final int SCORE_PER_GOLD = 10;
    private static final double TEXT_RAISE = 10;
    private static final int TOWER_GAP = 4;
    private static final int CLICK_MARGIN = 6;

    private final GameMap map;
    private final WaveManager waveManager;
    private final ArrayList<Enemy> enemies;
    private final ArrayList<Tower> towers;
    private final ArrayList<Bullet> bullets;
    private final ArrayList<Effect> effects;
    private int money;
    private int lives;
    private int score;
    private boolean isWaveRunning;
    private boolean isGameOver;
    private boolean isVictory;

    /**
     * Creates a new game with the starting gold and lives.
     */
    public GameLogic() {
        map = new GameMap();
        waveManager = new WaveManager();
        enemies = new ArrayList<Enemy>();
        towers = new ArrayList<Tower>();
        bullets = new ArrayList<Bullet>();
        effects = new ArrayList<Effect>();
        money = START_MONEY;
        lives = START_LIVES;
        score = 0;
    }

    /**
     * Updates the whole game for one frame.
     *
     * @param dt seconds passed since the last frame
     */
    public void update(double dt) {
        if (isGameOver || isVictory) {
            return;
        }
        waveManager.update(dt, this);
        updateEntities(dt);
        checkEnemies();
        removeFinished();
        checkWaveEnd();
    }

    private void updateEntities(double dt) {
        for (Enemy e : new ArrayList<Enemy>(enemies)) {
            e.update(dt, this);
        }
        for (Tower t : towers) {
            t.update(dt, this);
        }
        for (Bullet b : new ArrayList<Bullet>(bullets)) {
            b.update(dt, this);
        }
        for (Effect f : new ArrayList<Effect>(effects)) {
            f.update(dt, this);
        }
    }

    private void checkEnemies() {
        for (Enemy e : enemies) {
            if (e.isRemoved()) {
                continue;
            }
            if (e.isDead()) {
                money += e.getReward();
                score += e.getReward() * SCORE_PER_GOLD;
                effects.add(new DeathPuff(e.getX(), e.getY(), e.getSize()));
                effects.add(new FloatingText(e.getX(), e.getY() - TEXT_RAISE, "+" + e.getReward(), Color.GOLD));
                SoundManager.play("enemy_die");
                e.remove();
            } else if (e.hasReachedEnd()) {
                loseLives(e.getDamageToBase());
                e.remove();
            }
        }
    }

    private void removeFinished() {
        for (int i = enemies.size() - 1; i >= 0; i--) {
            if (enemies.get(i).isRemoved()) {
                enemies.remove(i);
            }
        }
        for (int i = bullets.size() - 1; i >= 0; i--) {
            if (bullets.get(i).isRemoved()) {
                bullets.remove(i);
            }
        }
        for (int i = effects.size() - 1; i >= 0; i--) {
            if (effects.get(i).isRemoved()) {
                effects.remove(i);
            }
        }
    }

    private void checkWaveEnd() {
        if (!isWaveRunning || isGameOver) {
            return;
        }
        if (!waveManager.isSpawning() && enemies.isEmpty()) {
            isWaveRunning = false;
            if (waveManager.isLastWave()) {
                isVictory = true;
                SoundManager.play("victory");
            } else {
                money += WAVE_BONUS;
                SoundManager.play("wave_clear");
            }
        }
    }

    /**
     * Starts the next wave if no wave is running.
     *
     * @return true if the wave started
     */
    public boolean startNextWave() {
        if (isWaveRunning || isGameOver || isVictory || waveManager.isLastWave()) {
            return false;
        }
        double[] start = map.getWaypoints().get(0);
        waveManager.startNextWave(start[0], start[1]);
        isWaveRunning = true;
        SoundManager.play("wave_start");
        return true;
    }

    /**
     * Removes lives. The game is over when no lives are left.
     *
     * @param amount how many lives to lose
     */
    public void loseLives(int amount) {
        lives -= amount;
        SoundManager.play("life_lost");
        if (lives <= 0) {
            lives = 0;
            isGameOver = true;
            SoundManager.play("game_over");
        }
    }

    /**
     * Deals damage to an enemy.
     *
     * @param enemy the enemy to use
     * @param damage the damage to deal
     */
    public void damageEnemy(Enemy enemy, int damage) {
        enemy.takeDamage(damage);
    }

    /**
     * Checks whether a tower can be built at a point.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @return true if the point is free grass
     */
    public boolean canPlaceTower(double x, double y) {
        boolean isPlaceable = map.isBuildable(x, y);
        for (Tower t : towers) {
            if (t.distanceTo(x, y) < GameMap.TOWER_RADIUS * 2 + TOWER_GAP) {
                isPlaceable = false;
            }
        }
        return isPlaceable;
    }

    /**
     * Returns how many waves were cleared.
     *
     * @return the waves cleared
     */
    public int getWavesCleared() {
        if (isWaveRunning) {
            return getWave() - 1;
        }
        return getWave();
    }

    /**
     * Checks whether a tower type is unlocked.
     *
     * @param type the tower type
     * @return true if it is unlocked
     */
    public boolean isUnlocked(TowerType type) {
        return getWavesCleared() >= type.getUnlockAfterWave();
    }

    /**
     * Counts the unlocked tower types.
     *
     * @return the number of unlocked types
     */
    public int countUnlocked() {
        int count = 0;
        for (TowerType type : TowerType.values()) {
            if (isUnlocked(type)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Checks whether a living boss is on the map.
     *
     * @return true if a boss is alive
     */
    public boolean hasBoss() {
        for (Enemy e : enemies) {
            if (e.isBoss() && !e.isDead()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Builds a tower if it is unlocked, the place is free and there is enough gold.
     *
     * @param type the tower type
     * @param x the x position on the map
     * @param y the y position on the map
     * @return true if the tower was built
     */
    public boolean buyTower(TowerType type, double x, double y) {
        if (!isUnlocked(type) || !canPlaceTower(x, y) || money < type.getCost()) {
            return false;
        }
        money -= type.getCost();
        towers.add(type.createTower(x, y));
        SoundManager.play("place");
        return true;
    }

    /**
     * Upgrades a tower if there is enough gold.
     *
     * @param tower the tower to change
     * @return true if the tower was upgraded
     */
    public boolean upgradeTower(Tower tower) {
        if (tower == null || !tower.canUpgrade() || money < tower.getUpgradeCost()) {
            return false;
        }
        money -= tower.getUpgradeCost();
        tower.upgrade();
        SoundManager.play("upgrade");
        return true;
    }

    /**
     * Sells a tower and gives back part of the gold.
     *
     * @param tower the tower to change
     * @return true if the tower was sold
     */
    public boolean sellTower(Tower tower) {
        if (tower == null || !towers.contains(tower)) {
            return false;
        }
        money += tower.getSellValue();
        towers.remove(tower);
        SoundManager.play("sell");
        return true;
    }

    /**
     * Finds the tower at a point.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @return the tower, or null if there is none
     */
    public Tower getTowerAt(double x, double y) {
        for (Tower t : towers) {
            if (t.distanceTo(x, y) <= GameMap.TOWER_RADIUS + CLICK_MARGIN) {
                return t;
            }
        }
        return null;
    }

    /**
     * Adds an enemy to the map.
     *
     * @param enemy the enemy to use
     */
    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    /**
     * Adds a bullet to the map.
     *
     * @param bullet the bullet to add
     */
    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }

    /**
     * Adds an effect to the map.
     *
     * @param effect the effect to add
     */
    public void addEffect(Effect effect) {
        effects.add(effect);
    }

    /**
     * Returns the map.
     *
     * @return the map
     */
    public GameMap getMap() {
        return map;
    }

    /**
     * Returns the wave manager.
     *
     * @return the wave manager
     */
    public WaveManager getWaveManager() {
        return waveManager;
    }

    /**
     * Returns the enemies on the map.
     *
     * @return the enemy list
     */
    public ArrayList<Enemy> getEnemies() {
        return enemies;
    }

    /**
     * Returns the towers on the map.
     *
     * @return the tower list
     */
    public ArrayList<Tower> getTowers() {
        return towers;
    }

    /**
     * Returns the bullets on the map.
     *
     * @return the bullet list
     */
    public ArrayList<Bullet> getBullets() {
        return bullets;
    }

    /**
     * Returns the effects on the map.
     *
     * @return the effect list
     */
    public ArrayList<Effect> getEffects() {
        return effects;
    }

    /**
     * Returns the gold.
     *
     * @return the gold
     */
    public int getMoney() {
        return money;
    }

    /**
     * Returns the lives left.
     *
     * @return the lives
     */
    public int getLives() {
        return lives;
    }

    /**
     * Returns the score.
     *
     * @return the score
     */
    public int getScore() {
        return score;
    }

    /**
     * Returns the current wave number.
     *
     * @return the wave number
     */
    public int getWave() {
        return waveManager.getCurrentWave();
    }

    /**
     * Checks whether a wave is running.
     *
     * @return true if a wave is running
     */
    public boolean isWaveRunning() {
        return isWaveRunning;
    }

    /**
     * Checks whether the player lost.
     *
     * @return true if no lives are left
     */
    public boolean isGameOver() {
        return isGameOver;
    }

    /**
     * Checks whether the player won.
     *
     * @return true if the last wave was cleared
     */
    public boolean isVictory() {
        return isVictory;
    }
}
