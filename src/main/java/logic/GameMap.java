package logic;

import java.util.ArrayList;

/**
 * The map with the enemy path and the places where towers cannot be built.
 */
public class GameMap {
    /** The width of the map. */
    public static final int WIDTH = 1120;
    /** The height of the map. */
    public static final int HEIGHT = 630;
    /** Half the width of the enemy path. */
    public static final double PATH_HALF_WIDTH = 23;
    /** The space one tower takes from its center. */
    public static final double TOWER_RADIUS = 20;

    private static final int EDGE_MARGIN = 15;
    private static final int AREA_X = 0;
    private static final int AREA_Y = 1;
    private static final int AREA_WIDTH = 2;
    private static final int AREA_HEIGHT = 3;
    private static final int[][] PATH_POINTS = {
            {155, 643}, {155, 258}, {263, 258}, {263, 476}, {480, 476}, {480, 364}, {378, 364}, {378, 258},
            {709, 258}, {709, 364}, {604, 364}, {604, 476}, {830, 476}, {830, 384}, {983, 384}, {983, 117},
    };
    private static final double[][] BLOCKED_AREAS = {
            {0, 0, WIDTH, 92},
            {740, 0, 380, 140},
            {0, 585, WIDTH, 45},
            {95, 530, 125, 100},
            {870, 440, 250, 190},
    };

    private final ArrayList<double[]> waypoints;
    private final ArrayList<double[]> blockedAreas;

    /**
     * Creates the map with its path and blocked areas.
     */
    public GameMap() {
        waypoints = new ArrayList<double[]>();
        for (int i = 0; i < PATH_POINTS.length; i++) {
            waypoints.add(new double[]{PATH_POINTS[i][0], PATH_POINTS[i][1]});
        }

        blockedAreas = new ArrayList<double[]>();
        for (int i = 0; i < BLOCKED_AREAS.length; i++) {
            blockedAreas.add(BLOCKED_AREAS[i]);
        }
    }

    /**
     * Checks whether a point is inside the map.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @return true if it is inside
     */
    public boolean isInside(double x, double y) {
        return x >= EDGE_MARGIN && x <= WIDTH - EDGE_MARGIN && y >= EDGE_MARGIN && y <= HEIGHT - EDGE_MARGIN;
    }

    /**
     * Returns the distance from a point to the closest part of the path.
     *
     * @param px the x position of the point
     * @param py the y position of the point
     * @return the distance in pixels
     */
    public double distanceToPath(double px, double py) {
        double best = Double.MAX_VALUE;
        for (int i = 0; i < waypoints.size() - 1; i++) {
            double[] a = waypoints.get(i);
            double[] b = waypoints.get(i + 1);
            double d = distanceToSegment(px, py, a[0], a[1], b[0], b[1]);
            if (d < best) {
                best = d;
            }
        }
        return best;
    }

    private double distanceToSegment(double px, double py, double ax, double ay, double bx, double by) {
        double dx = bx - ax;
        double dy = by - ay;
        double lengthSquared = dx * dx + dy * dy;
        double t = ((px - ax) * dx + (py - ay) * dy) / lengthSquared;
        if (t < 0) {
            t = 0;
        }
        if (t > 1) {
            t = 1;
        }
        double cx = ax + t * dx;
        double cy = ay + t * dy;
        return Math.sqrt((px - cx) * (px - cx) + (py - cy) * (py - cy));
    }

    /**
     * Checks whether a point is on the path.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @return true if it is on the path
     */
    public boolean isOnPath(double x, double y) {
        return distanceToPath(x, y) <= PATH_HALF_WIDTH;
    }

    /**
     * Checks whether a point is in a blocked area.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @return true if it is blocked
     */
    public boolean isBlocked(double x, double y) {
        for (double[] area : blockedAreas) {
            boolean isInsideX = x >= area[AREA_X] && x <= area[AREA_X] + area[AREA_WIDTH];
            boolean isInsideY = y >= area[AREA_Y] && y <= area[AREA_Y] + area[AREA_HEIGHT];
            if (isInsideX && isInsideY) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether a tower can be built at a point on the map.
     *
     * @param x the x position on the map
     * @param y the y position on the map
     * @return true if it is buildable
     */
    public boolean isBuildable(double x, double y) {
        if (!isInside(x, y) || isBlocked(x, y)) {
            return false;
        }
        return distanceToPath(x, y) > PATH_HALF_WIDTH + TOWER_RADIUS;
    }

    /**
     * Returns the corners of the path in walking order.
     *
     * @return the waypoint list
     */
    public ArrayList<double[]> getWaypoints() {
        return waypoints;
    }
}
