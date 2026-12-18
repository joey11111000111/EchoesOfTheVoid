package hu.kovtamas.echoesofthevoid.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import hu.kovtamas.echoesofthevoid.FlightWind;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    // Skip only the periodic vanilla gliding charge. Keep all other durability and flight events.
    @WrapWithCondition(method = "updateFallFlying", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private boolean echoesOfTheVoid$wear(ItemStack stack, int damage, LivingEntity wearer, EquipmentSlot slot) {
        return !stack.is(Items.ELYTRA) || !(wearer instanceof ServerPlayer player) || !FlightWind.supports(player);
    }
}
