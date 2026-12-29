package hu.kovtamas.echoesofthevoid;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.sounds.Music;
import net.minecraft.world.level.Level;

public final class WidowMusic {
    static final Music BATTLE = new Music(Holder.direct(GardenContent.BATTLE_IN_THE_CAGE), 0, 0, true);
    static final Music LONGING = new Music(Holder.direct(GardenContent.LONGING), 0, 0, true);
    private static final Random RANDOM = new Random();
    private static LongingSchedule schedule = new LongingSchedule();
    private static Widow opponent;
    private static boolean onShore;

    static void reset() {
        opponent = null;
        onShore = false;
        schedule = new LongingSchedule();
    }

    public static Music select(Minecraft client, Music original) {
        var player = client.player;
        var level = client.level;
        var manager = client.getMusicManager();
        boolean inEnd = level != null && level.dimension() == Level.END && player != null;
        boolean fighter = inEnd && player.isAlive() && !player.isSpectator() && !player.isCreative();
        if (fighter) {
            for (var w : ClientWidows.LOADED) {
                if (w.getType() == Widow.BODY && w.level() == level && !w.finished()
                        && w.isAlive() && w.inside(player)) {
                    opponent = w;
                    return BATTLE;
                }
            }
        }
        manager.stopPlaying(BATTLE);
        if (opponent != null) {
            // The field closes before the victory animation ends. Remember which duel we were in.
            if (inEnd) {
                boolean won = fighter && opponent.level() == level && opponent.finished();
                schedule.afterDuel(level.getGameTime(), won);
            }
            opponent = null;
        }
        if (!inEnd || original == null || !original.sound().value().location().equals(GardenContent.LONGING.location())) {
            schedule.cancelVictory();
            onShore = false;
            return original;
        }

        if (!fighter) schedule.cancelVictory();
        boolean playing = manager.isPlayingMusic(LONGING);
        if (!onShore && !playing && original.replaceCurrentMusic()) manager.stopPlaying();
        onShore = true;
        if (!player.isAlive()) return null;
        // Vanilla can carry a short delay over from a menu or battle. Offer the track only
        // when due, then use its normal delays so the last tick cannot immediately loop it.
        if (schedule.ready(level.getGameTime(), playing, original.minDelay(), original.maxDelay(), RANDOM)) {
            return LONGING;
        }
        return playing ? original : null;
    }
}
