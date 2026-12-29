package hu.kovtamas.echoesofthevoid.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import hu.kovtamas.echoesofthevoid.AnchorDrops;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Block.class)
abstract class AnchorBlockMixin {
    @WrapOperation(method="dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
            at=@At(value="INVOKE", target="Ljava/util/List;forEach(Ljava/util/function/Consumer;)V"))
    private static void echoes$mined(List<ItemStack> drops, Consumer<ItemStack> emit, Operation<Void> original,
            BlockState state, Level level, BlockPos pos, BlockEntity blockEntity, Entity source, ItemStack tool) {
        if (source instanceof Player && !drops.isEmpty()) {
            AnchorDrops.mining(level, () -> original.call(drops, emit));
        } else original.call(drops, emit);
    }

    @ModifyArg(method="popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V",
            at=@At(value="INVOKE", target="Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), index=0)
    private static Entity echoes$floatDrop(Entity entity) {
        if (entity instanceof ItemEntity item) AnchorDrops.spawn(item);
        return entity;
    }
}
