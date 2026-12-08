package logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameMapTest {
    @Test
    void testOnPath() {
        GameMap map = new GameMap();
        assertTrue(map.isOnPath(155, 400));
        assertTrue(map.isOnPath(500, 258));
        assertTrue(map.isOnPath(983, 200));
        assertFalse(map.isOnPath(209, 360));
    }

    @Test
    void testDistanceToPath() {
        GameMap map = new GameMap();
        assertEquals(0, map.distanceToPath(155, 400), 0.001);
        assertEquals(54, map.distanceToPath(209, 360), 0.001);
    }

    @Test
    void testBuildable() {
        GameMap map = new GameMap();
        assertTrue(map.isBuildable(209, 360));
        assertFalse(map.isBuildable(155, 400));
        assertFalse(map.isBuildable(180, 400));
        assertFalse(map.isBuildable(500, 50));
        assertFalse(map.isBuildable(5, 300));
        assertFalse(map.isBuildable(1000, 550));
    }

    @Test
    void testWaypoints() {
        GameMap map = new GameMap();
        assertEquals(16, map.getWaypoints().size());
        double[] first = map.getWaypoints().get(0);
        assertEquals(155, first[0], 0.001);
        assertEquals(643, first[1], 0.001);
    }
}
