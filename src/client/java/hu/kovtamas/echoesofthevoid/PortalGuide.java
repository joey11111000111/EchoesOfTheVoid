package hu.kovtamas.echoesofthevoid;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static hu.kovtamas.echoesofthevoid.PortalPath.*;

public final class PortalGuide {
    static StrongholdSignal signal = StrongholdSignal.NONE;
    static PortalGuide current;
    final BlockPos origin;
    final PortalPath path;
    int cursor;
    private final LongOpenHashSet chunks = new LongOpenHashSet();
    private final BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
    private boolean dirty;
    private int age;

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(StrongholdSignal.TYPE, (packet, ctx) -> {
            signal = packet;
            current = null;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> {
            signal = StrongholdSignal.NONE;
            current = null;
        });
        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((mc, level) -> current = null);
        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> chunkChanged(chunk.getPos()));
        ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> chunkChanged(chunk.getPos()));
        ClientTickEvents.END_CLIENT_TICK.register(PortalGuide::tick);
        PortalRibbon.register();
    }

    private static void chunkChanged(ChunkPos pos) {
        if (current != null && current.chunks.contains(pos.pack())) current.dirty = true;
    }

    public static void changed(ClientLevel level, BlockPos pos, BlockState before, BlockState after) {
        var guide = current;
        if (guide == null || guide.dirty || !guide.path.sampled(pos)) return;
        if (type(level, pos, before) != type(level, pos, after)) guide.dirty = true;
    }

    private static byte type(ClientLevel level, BlockPos pos, BlockState state) {
        if (state.isAir()) return CLEAR;
        if (state.is(Blocks.BEDROCK) || state.is(Blocks.BARRIER)) return BARRIER;
        if (state.getFluidState().is(FluidTags.LAVA) || state.is(Blocks.FIRE)
                || state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.END_PORTAL)) return UNSAFE;
        if (state.getBlock() instanceof DoorBlock) return DOOR;
        if (!state.getCollisionShape(level, pos).isEmpty()) return SOLID;
        return state.getFluidState().is(FluidTags.WATER) ? WATER : CLEAR;
    }

    private PortalGuide(ClientLevel level, BlockPos origin, BlockPos portal) {
        this.origin = origin;
        path = new PortalPath(origin, portal, (x,y,z) -> {
            chunks.add(ChunkPos.pack(x >> 4, z >> 4));
            if (!level.hasChunk(x >> 4, z >> 4) || level.isOutsideBuildHeight(y)) return UNKNOWN;
            probe.set(x,y,z);
            return type(level, probe, level.getBlockState(probe));
        });
    }

    static boolean visible(Minecraft mc) {
        return signal.portal().isPresent() && mc.player != null && mc.level != null
                && mc.level.dimension() == Level.OVERWORLD
                && mc.player.getItemBySlot(EquipmentSlot.HEAD).is(GardenContent.LENS);
    }

    private static void tick(Minecraft mc) {
        if (!signal.inside() || !visible(mc)) {
            current = null;
            return;
        }
        if (mc.isPaused()) return;
        var pos = mc.player.position();
        if (current == null || current.restart(pos)) {
            current = new PortalGuide(mc.level, mc.player.blockPosition(), signal.portal().orElseThrow());
        }
        current.age++;
        current.path.advance(320);
    }

    private boolean restart(Vec3 player) {
        // Coalesce blasts and multi-block edits. Keep walking along the cached path.
        if (dirty && age >= 4) return true;
        var steps = path.result();
        if (steps == null) return origin.distToCenterSqr(player) > 16*16;
        if (steps.isEmpty()) return origin.distToCenterSqr(player) > 4;
        double best = Double.MAX_VALUE;
        int end = Math.min(steps.size(), cursor + 12);
        for (int i = Math.max(0, cursor-2); i < end; i++) {
            double d = steps.get(i).pos().distToCenterSqr(player);
            if (d < best) {
                best = d;
                cursor = i;
            }
        }
        return best > 3.5;
    }
}
