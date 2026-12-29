package hu.kovtamas.echoesofthevoid;

import java.util.random.RandomGenerator;

/** One opening roll per level. Brief trips across the biome border keep the same deadline. */
final class LongingSchedule {
    static final int VICTORY_DELAY = 12 * 20;
    private enum Phase { FIRST_VISIT, NEEDS_DELAY, WAITING, VICTORY }
    private Phase phase = Phase.FIRST_VISIT;
    private long due;

    void afterDuel(long now, boolean won) {
        phase = won ? Phase.VICTORY : Phase.NEEDS_DELAY;
        due = now + VICTORY_DELAY;
    }

    void cancelVictory() {
        if (phase == Phase.VICTORY) phase = Phase.NEEDS_DELAY;
    }

    boolean ready(long now, boolean playing, int minDelay, int maxDelay, RandomGenerator random) {
        if (playing) {
            phase = Phase.NEEDS_DELAY;
            return false;
        }
        if (phase == Phase.FIRST_VISIT || phase == Phase.NEEDS_DELAY) {
            boolean immediate = phase == Phase.FIRST_VISIT && random.nextInt(10) == 0;
            due = immediate ? now : now + random.nextInt(minDelay, maxDelay + 1);
            phase = Phase.WAITING;
        }
        return now >= due;
    }
}
