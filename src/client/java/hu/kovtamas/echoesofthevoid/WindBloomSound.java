package hu.kovtamas.echoesofthevoid;

import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** A mono source on the column at ear height, separate from the stereo biome wind. */
public final class WindBloomSound extends AbstractTickableSoundInstance {
    private final WindBloom.Current bloom;

    private WindBloomSound(WindBloom.Current bloom, Vec3 point) {
        super(GardenContent.UPDRAFT, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.bloom = bloom;
        looping = true;
        attenuation = Attenuation.LINEAR;
        volume = 0.012f;
        moveTo(point);
    }

    public static void register() {
        WindBloom.Current.camera = () -> Minecraft.getInstance().gameRenderer.getMainCamera().position();
        var nearby = new Nearby();
        ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof WindBloom.Current wind) nearby.loaded.add(wind);
        });
        ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((entity, level) -> {
            if (entity instanceof WindBloom.Current wind) nearby.loaded.remove(wind);
        });
        ClientTickEvents.END_CLIENT_TICK.register(nearby::listen);
    }

    private void moveTo(Vec3 point) {
        x = point.x;
        y = point.y;
        z = point.z;
    }

    @Override
    public void tick() {
        var client = Minecraft.getInstance();
        var ear = client.gameRenderer.getMainCamera().position();
        var point = bloom.nearestPoint(ear);
        if (bloom.isRemoved() || bloom.getLevel() != client.level || point == null
                || point.distanceToSqr(ear) >= 16 * 16) {
            stop();
            return;
        }
        moveTo(point);
        volume = Math.min(0.13f, volume + 0.012f);
    }

    // At most one loop. Keep it until it fades out rather than stacking neighbouring vents.
    private static final class Nearby {
        final Set<WindBloom.Current> loaded = new HashSet<>();
        WindBloomSound playing;
        int ticks;

        void listen(Minecraft client) {
            if (client.level == null) {
                loaded.clear();
                playing = null;
                return;
            }
            if (++ticks % 4 != 0) return;
            // A dimension change can replace the client level without a tick in the menu.
            loaded.removeIf(wind -> wind.isRemoved() || wind.getLevel() != client.level);
            var manager = client.getSoundManager();
            if (playing != null) {
                if (loaded.contains(playing.bloom) && !playing.isStopped() && manager.isActive(playing)) return;
                playing.stop();
                playing = null;
            }
            if (loaded.isEmpty()) return;
            var ear = client.gameRenderer.getMainCamera().position();
            double best = 15 * 15;
            WindBloom.Current closest = null;
            for (var wind : loaded) {
                double distance = wind.distanceToSqr(ear);
                if (distance < best) {
                    closest = wind;
                    best = distance;
                }
            }
            if (closest != null) {
                playing = new WindBloomSound(closest, closest.nearestPoint(ear));
                manager.play(playing);
            }
        }
    }
}
