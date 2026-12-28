package hu.kovtamas.echoesofthevoid;

// Interpolate the field of view, independent of frame rate.
final class ZoomSteps {
    // Reciprocal magnifications from 3x to 8x, spaced by 5/3 per wheel step.
    private static final float[] SCALES = {1f/3, 3f/14, 3f/19, 1f/8};
    private static final long TRANSITION = 100_000_000L;
    private int step;
    private double remainder;
    private long start;
    private float from;

    void reset() {
        if (step == 0) return;
        step = 0;
        remainder = 0;
    }

    float scale(long now) {
        if (step == 0) {
            start = now;
            from = 1;
            step = 1;
        }
        float target = SCALES[step - 1];
        long elapsed = now - start;
        if (elapsed >= TRANSITION) return target;
        return from + (target - from) * ((float) elapsed / TRANSITION);
    }

    void scroll(double delta, long now) {
        float current = scale(now);
        if (delta * remainder < 0) remainder = 0;
        remainder += delta;
        int clicks = (int) remainder;
        remainder -= clicks;
        int next = Math.clamp((long) step + clicks, 1, SCALES.length);
        if (step == next) return;
        from = current;
        start = now;
        step = next;
    }
}
