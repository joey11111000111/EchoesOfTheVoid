package hu.kovtamas.echoesofthevoid.mixin;

import java.util.List;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import hu.kovtamas.echoesofthevoid.DuelField;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerExplosion.class)
abstract class DuelExplosionMixin {
    @ModifyReturnValue(method="calculateExplodedPositions", at=@At("RETURN"))
    private List<BlockPos> echoes$protectDeck(List<BlockPos> blocks) {
        DuelField.shieldBlocks(((ServerExplosion)(Object)this).level(),blocks);
        return blocks;
    }
}
