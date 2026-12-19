package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A mono source on the column at ear height, separate from the stereo biome wind. */
public final class WindBloomSound extends AbstractTickableSoundInstance {
    private static final int START_DISTANCE = 15;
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
            if (entity instanceof WindBloom.Current wind) {
                nearby.useLevel(level);
                nearby.loaded.put(wind.getBlockPos(), wind);
            }
        });
        ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((entity, level) -> {
            // A replacement may already occupy this position.
            if (entity instanceof WindBloom.Current wind && nearby.contains(wind))
                nearby.loaded.remove(wind.getBlockPos());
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
        Level current;
        FieldIndex<WindBloom.Current> loaded;
        WindBloomSound playing;
        int ticks;

        void useLevel(Level level) {
            if (current == level) return;
            if (playing != null) playing.stop();
            playing = null;
            current = level;
            loaded = level == null ? null : new FieldIndex<>(wind -> START_DISTANCE);
        }

        boolean contains(WindBloom.Current wind) {
            return loaded != null && loaded.get(wind.getBlockPos()) == wind;
        }

        void listen(Minecraft client) {
            useLevel(client.level);
            if (loaded == null || ++ticks % 4 != 0) return;
            var manager = client.getSoundManager();
            if (playing != null) {
                if (contains(playing.bloom) && !playing.isStopped() && manager.isActive(playing)) return;
                playing.stop();
                playing = null;
            }
            if (loaded.all().isEmpty()) return;
            var ear = client.gameRenderer.getMainCamera().position();
            double best = START_DISTANCE * START_DISTANCE;
            WindBloom.Current closest = null;
            for (var wind : loaded.at(ear)) {
                if (wind.isRemoved() || wind.getLevel() != current) continue;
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
