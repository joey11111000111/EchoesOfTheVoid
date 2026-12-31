package hu.kovtamas.echoesofthevoid.mixin;

import hu.kovtamas.echoesofthevoid.NacreRevision;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
abstract class NacreChunkMixin implements NacreRevision {
    @Unique private Object echoesNacreRevision;

    @Override public Object echoesOfTheVoidRevision() {
        if (echoesNacreRevision == null) echoesNacreRevision = new Object();
        return echoesNacreRevision;
    }

    @Inject(method = "setBlockState", at = @At("RETURN"))
    private void echoesNacreEdit(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> result) {
        if (echoesNacreRevision != null && NacreRevision.changed(result.getReturnValue(), state))
            echoesNacreRevision = null;
    }
}
