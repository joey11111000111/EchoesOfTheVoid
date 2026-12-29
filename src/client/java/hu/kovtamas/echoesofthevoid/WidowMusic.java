package hu.kovtamas.echoesofthevoid;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.sounds.Music;
import net.minecraft.world.level.Level;

public final class WidowMusic {
    static final Music EARLY = new Music(Holder.direct(GardenContent.CAGE_EARLY), 0, 0, true);
    static final Music FINAL = new Music(Holder.direct(GardenContent.CAGE_FINAL), 0, 0, true);

    public static Music select(Minecraft client, Music original) {
        var player = client.player;
        if (client.level != null && client.level.dimension() == Level.END && player != null
                && player.isAlive() && !player.isSpectator() && !player.isCreative()) {
            for (var w : ClientWidows.LOADED) {
                if (w.getType() == Widow.BODY && w.level() == client.level && !w.finished()
                        && w.isAlive() && w.inside(player)) {
                    return w.aerial() ? FINAL : EARLY;
                }
            }
        }
        // Some destinations do not replace the previous track on their own.
        var music = client.getMusicManager();
        music.stopPlaying(EARLY);
        music.stopPlaying(FINAL);
        return original;
    }
}
