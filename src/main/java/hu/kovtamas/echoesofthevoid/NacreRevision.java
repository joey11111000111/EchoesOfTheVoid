package hu.kovtamas.echoesofthevoid;

import net.minecraft.world.level.block.state.BlockState;

/** Identity changes on chunk replacement or a Nacre edit, never retains a chunk. */
public interface NacreRevision {
    Object echoesOfTheVoidRevision();

    static boolean changed(BlockState old, BlockState next) {
        return old != null && old.getBlock() != next.getBlock()
                && (old.is(GardenContent.NACRE) || next.is(GardenContent.NACRE));
    }
}
