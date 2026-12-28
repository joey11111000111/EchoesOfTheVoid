package hu.kovtamas.echoesofthevoid.client.mixin;

import hu.kovtamas.echoesofthevoid.PortalGuide;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
abstract class StrongholdBlockMixin {
    @Inject(method = "setBlocksDirty", at = @At("HEAD"))
    private void echoesOfTheVoid$terrain(BlockPos pos, BlockState before, BlockState after, CallbackInfo ci) {
        PortalGuide.changed((ClientLevel)(Object)this, pos, before, after);
    }
}
