package hu.kovtamas.echoesofthevoid;

// Interpolate the field of view, independent of frame rate. Each press starts at 4x.
final class ZoomSteps {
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
        float target = 1f / (2 + 2 * step);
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
        int next = Math.clamp((long) step + clicks, 1, 3);
        if (step == next) return;
        from = current;
        start = now;
        step = next;
    }
}
