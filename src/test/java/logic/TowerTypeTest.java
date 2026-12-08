package logic;

import entity.tower.ArcherTower;
import entity.tower.BallistaTower;
import entity.tower.CannonTower;
import entity.tower.FireTower;
import entity.tower.IceTower;
import entity.tower.LightningTower;
import entity.tower.Tower;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TowerTypeTest {
    @Test
    void testCreateCorrectTower() {
        assertTrue(TowerType.ARCHER.createTower(0, 0) instanceof ArcherTower);
        assertTrue(TowerType.CANNON.createTower(0, 0) instanceof CannonTower);
        assertTrue(TowerType.BALLISTA.createTower(0, 0) instanceof BallistaTower);
        assertTrue(TowerType.ICE.createTower(0, 0) instanceof IceTower);
        assertTrue(TowerType.FIRE.createTower(0, 0) instanceof FireTower);
        assertTrue(TowerType.LIGHTNING.createTower(0, 0) instanceof LightningTower);
    }

    @Test
    void testCreatedTowerPosition() {
        Tower tower = TowerType.CANNON.createTower(120, 340);
        assertEquals(120, tower.getX(), 0.001);
        assertEquals(340, tower.getY(), 0.001);
    }

    @Test
    void testCostMatchesTower() {
        for (TowerType type : TowerType.values()) {
            Tower tower = type.createTower(0, 0);
            assertEquals(type.getCost(), tower.getTotalSpent());
            assertEquals(type.getDisplayName(), tower.getName());
        }
    }

    @Test
    void testUnlockOrder() {
        TowerType[] types = TowerType.values();
        assertEquals(0, types[0].getUnlockAfterWave());
        for (int i = 1; i < types.length; i++) {
            assertTrue(types[i].getUnlockAfterWave() > types[i - 1].getUnlockAfterWave());
        }
    }

    @Test
    void testLightningIsMostExpensive() {
        for (TowerType type : TowerType.values()) {
            assertTrue(type.getCost() <= TowerType.LIGHTNING.getCost());
        }
    }

    @Test
    void testImageName() {
        assertEquals("tower_archer_1", TowerType.ARCHER.getImageName());
    }
}
