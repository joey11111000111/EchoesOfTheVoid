package hu.kovtamas.echoesofthevoid.mixin;

import hu.kovtamas.echoesofthevoid.AnchorDrops;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
abstract class AnchorItemMixin {
    @Inject(method="tick", at=@At("HEAD"))
    private void echoes$float(CallbackInfo ci) {
        AnchorDrops.tick((ItemEntity)(Object)this);
    }

    @Inject(method="tryToMerge", at=@At("HEAD"), cancellable=true)
    private void echoes$separateThrownItems(ItemEntity other, CallbackInfo ci) {
        if (AnchorDrops.held((ItemEntity)(Object)this) != AnchorDrops.held(other)) ci.cancel();
    }
}
