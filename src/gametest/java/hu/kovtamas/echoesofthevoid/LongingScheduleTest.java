package hu.kovtamas.echoesofthevoid;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Random;

public final class LongingScheduleTest {
    private static final class Rolls extends Random {
        final int opening;
        int entries, delays;

        Rolls(int opening) { this.opening = opening; }

        @Override public int nextInt(int bound) {
            assert bound == 10;
            entries++;
            return opening;
        }

        @Override public int nextInt(int origin, int bound) {
            delays++;
            return opening % 2 == 0 ? origin : bound - 1;
        }
    }

    public static void main(String[] args) throws Exception {
        int min, max;
        try (var in = LongingScheduleTest.class.getResourceAsStream(
                "/data/echoes_of_the_void/worldgen/biome/inverted_peaks.json")) {
            var music = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .getAsJsonObject().getAsJsonObject("attributes")
                    .getAsJsonObject("minecraft:audio/background_music").getAsJsonObject("default");
            min = music.get("min_delay").getAsInt();
            max = music.get("max_delay").getAsInt();
            assert min == 9 * 1200 && max == 14 * 1200;
        }
        long start = 1L << 32;
        int immediate = 0;
        for (int roll = 0; roll < 10; roll++) {
            var clock = new LongingSchedule();
            var rng = new Rolls(roll);
            int gap = roll % 2 == 0 ? min : max;
            long now = start;
            if (clock.ready(now, false, min, max, rng)) {
                immediate++;
            } else {
                assert !clock.ready(now, false, min, max, rng);
                now += gap;
                assert !clock.ready(now - 1, false, min, max, rng);
                assert clock.ready(now, false, min, max, rng);
            }
            assert rng.entries == 1;
            assert !clock.ready(++now, true, min, max, rng);
            now += 3600;
            assert !clock.ready(now, false, min, max, rng);
            assert !clock.ready(now + gap - 1, false, min, max, rng);
            assert clock.ready(now + gap, false, min, max, rng);
            assert rng.entries == 1 && rng.delays == (roll == 0 ? 1 : 2);
        }
        assert immediate == 1;

        var clock = new LongingSchedule();
        var rng = new Rolls(0);
        int victoryDelay = 12 * 20;
        clock.afterDuel(start, false);
        assert !clock.ready(start, false, min, max, rng);
        assert !clock.ready(start + victoryDelay, false, min, max, rng);
        long won = start + victoryDelay + 1;
        clock.afterDuel(won, true);
        for (int tick = 0; tick < victoryDelay; tick++)
            assert !clock.ready(won + tick, false, min, max, rng);
        assert clock.ready(won + victoryDelay, false, min, max, rng);
        assert !clock.ready(won + victoryDelay + 1, true, min, max, rng);
        long cancelled = won + victoryDelay + 2;
        clock.afterDuel(cancelled, true);
        clock.cancelVictory();
        assert !clock.ready(cancelled + victoryDelay, false, min, max, rng);
        assert rng.entries == 0;
        System.out.println("Longing: 1/10 immediate, 9-14 min silence, victory cue after " + victoryDelay + " ticks");
    }
}
