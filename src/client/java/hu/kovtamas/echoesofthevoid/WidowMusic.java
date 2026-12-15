package hu.kovtamas.echoesofthevoid;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.sounds.Music;
import net.minecraft.world.level.Level;

public final class WidowMusic {
    private static final Music WALTZ = new Music(Holder.direct(GardenContent.WALTZ), 0, 0, true);

    public static Music select(Minecraft client, Music original) {
        var player = client.player;
        if (client.level != null && client.level.dimension() == Level.END && player != null
                && player.isAlive() && !player.isSpectator() && !player.isCreative()) {
            for (var entity : client.level.entitiesForRendering()) {
                if (entity instanceof Widow w && w.getType() == Widow.BODY && !w.finished() && w.isAlive()) {
                    // Keep the phrase intact on a short elytra turn outside the arena.
                    if (w.inside(player) || (client.getMusicManager().isPlayingMusic(WALTZ)
                            && player.position().distanceToSqr(w.center()) < 112 * 112)) return WALTZ;
                }
            }
        }
        // Some destinations do not replace the previous track on their own.
        if (client.getMusicManager().isPlayingMusic(WALTZ)) client.getMusicManager().stopPlaying(WALTZ);
        return original;
    }
}
