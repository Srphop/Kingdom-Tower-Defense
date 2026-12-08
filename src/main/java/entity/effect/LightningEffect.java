package entity.effect;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import utils.ColorUtils;

import java.util.ArrayList;
import java.util.Random;

/**
 * The lightning lines drawn between the enemies hit by a lightning bolt.
 */
public class LightningEffect extends Effect {
    private static final double LIFE_TIME = 0.45;
    private static final double FLICKER_RATE = 16;
    private static final int SEED_STEP = 1000;
    private static final int BRANCH_SEED_OFFSET = 7;
    private static final Color START_GLOW_COLOR = Color.rgb(200, 150, 255);
    private static final double START_GLOW_ALPHA = 0.5;
    private static final double START_GLOW_RADIUS = 18;
    private static final double START_GLOW_SIZE = 36;
    private static final Color OUTER_BOLT_COLOR = Color.rgb(150, 70, 255);
    private static final double OUTER_BOLT_ALPHA = 0.3;
    private static final double OUTER_BOLT_WIDTH = 12;
    private static final Color MIDDLE_BOLT_COLOR = Color.rgb(210, 170, 255);
    private static final double MIDDLE_BOLT_ALPHA = 0.85;
    private static final double MIDDLE_BOLT_WIDTH = 5;
    private static final Color BRANCH_COLOR = Color.rgb(220, 190, 255);
    private static final double BRANCH_ALPHA = 0.7;
    private static final Color HIT_GLOW_COLOR = Color.rgb(230, 200, 255);
    private static final double HIT_GLOW_ALPHA = 0.55;
    private static final double HIT_GLOW_RADIUS = 16;
    private static final double HIT_GLOW_SIZE = 32;
    private static final double HIT_CORE_ALPHA = 0.8;
    private static final double HIT_CORE_RADIUS = 5;
    private static final double HIT_CORE_SIZE = 10;
    private static final int BOLT_SEGMENTS = 9;
    private static final double RANDOM_CENTER = 0.5;
    private static final double BOLT_JITTER = 22;
    private static final double BRANCH_LINE_WIDTH = 1.5;
    private static final double BRANCH_START_MIN = 0.3;
    private static final double BRANCH_START_RANGE = 0.4;
    private static final double BRANCH_LENGTH = 50;
    private static final double BRANCH_BEND = 10;

    private final ArrayList<double[]> points;

    /**
     * Creates the lightning effect.
     *
     * @param path the points the lightning passes through
     */
    public LightningEffect(ArrayList<double[]> path) {
        super(path.get(0)[0], path.get(0)[1], LIFE_TIME);
        this.points = path;
    }

    @Override
    public void draw(GraphicsContext gc) {
        double alpha = 1 - getProgress();
        int flicker = (int) (getProgress() * FLICKER_RATE);
        double[] start = points.get(0);
        gc.setFill(ColorUtils.withAlpha(START_GLOW_COLOR, START_GLOW_ALPHA * alpha));
        gc.fillOval(start[0] - START_GLOW_RADIUS, start[1] - START_GLOW_RADIUS, START_GLOW_SIZE, START_GLOW_SIZE);
        for (int i = 0; i < points.size() - 1; i++) {
            long seed = i * SEED_STEP + flicker;
            drawSegment(gc, points.get(i), points.get(i + 1), alpha, seed);
        }
    }

    private void drawSegment(GraphicsContext gc, double[] a, double[] b, double alpha, long seed) {
        Color outer = ColorUtils.withAlpha(OUTER_BOLT_COLOR, OUTER_BOLT_ALPHA * alpha);
        Color middle = ColorUtils.withAlpha(MIDDLE_BOLT_COLOR, MIDDLE_BOLT_ALPHA * alpha);
        drawBolt(gc, a, b, OUTER_BOLT_WIDTH, outer, seed);
        drawBolt(gc, a, b, MIDDLE_BOLT_WIDTH, middle, seed);
        drawBolt(gc, a, b, 2, ColorUtils.withAlpha(Color.WHITE, alpha), seed);
        drawBranch(gc, a, b, ColorUtils.withAlpha(BRANCH_COLOR, BRANCH_ALPHA * alpha), seed + BRANCH_SEED_OFFSET);
        gc.setFill(ColorUtils.withAlpha(HIT_GLOW_COLOR, HIT_GLOW_ALPHA * alpha));
        gc.fillOval(b[0] - HIT_GLOW_RADIUS, b[1] - HIT_GLOW_RADIUS, HIT_GLOW_SIZE, HIT_GLOW_SIZE);
        gc.setFill(ColorUtils.withAlpha(Color.WHITE, HIT_CORE_ALPHA * alpha));
        gc.fillOval(b[0] - HIT_CORE_RADIUS, b[1] - HIT_CORE_RADIUS, HIT_CORE_SIZE, HIT_CORE_SIZE);
    }

    private void drawBolt(GraphicsContext gc, double[] a, double[] b, double width, Color color, long seed) {
        Random random = new Random(seed);
        gc.setStroke(color);
        gc.setLineWidth(width);
        double prevX = a[0];
        double prevY = a[1];
        for (int i = 1; i <= BOLT_SEGMENTS; i++) {
            double t = (double) i / BOLT_SEGMENTS;
            double nx = a[0] + (b[0] - a[0]) * t;
            double ny = a[1] + (b[1] - a[1]) * t;
            if (i < BOLT_SEGMENTS) {
                nx += (random.nextDouble() - RANDOM_CENTER) * BOLT_JITTER;
                ny += (random.nextDouble() - RANDOM_CENTER) * BOLT_JITTER;
            }
            gc.strokeLine(prevX, prevY, nx, ny);
            prevX = nx;
            prevY = ny;
        }
        gc.setLineWidth(1);
    }

    private void drawBranch(GraphicsContext gc, double[] a, double[] b, Color color, long seed) {
        Random random = new Random(seed);
        gc.setStroke(color);
        gc.setLineWidth(BRANCH_LINE_WIDTH);
        for (int k = 0; k < 2; k++) {
            double t = BRANCH_START_MIN + random.nextDouble() * BRANCH_START_RANGE;
            double sx = a[0] + (b[0] - a[0]) * t;
            double sy = a[1] + (b[1] - a[1]) * t;
            double ex = sx + (random.nextDouble() - RANDOM_CENTER) * BRANCH_LENGTH;
            double ey = sy + (random.nextDouble() - RANDOM_CENTER) * BRANCH_LENGTH;
            double bendX = (sx + ex) / 2 + (random.nextDouble() - RANDOM_CENTER) * BRANCH_BEND;
            gc.strokeLine(sx, sy, bendX, (sy + ey) / 2);
            gc.strokeLine((sx + ex) / 2, (sy + ey) / 2, ex, ey);
        }
        gc.setLineWidth(1);
    }
}
