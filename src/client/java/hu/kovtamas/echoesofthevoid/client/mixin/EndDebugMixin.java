package hu.kovtamas.echoesofthevoid.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DebugScreenOverlay.class)
abstract class EndDebugMixin {
    // Include the vanilla row only while F3 is open, without editing the saved profile.
    @ModifyExpressionValue(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;getCurrentlyEnabled()Ljava/util/Collection;"))
    private Collection<Identifier> echoes$endBiome(Collection<Identifier> entries) {
        var client = Minecraft.getInstance();
        if (client.level == null || client.level.dimension() != Level.END ||
                !client.debugEntries.isOverlayVisible() || client.showOnlyReducedInfo() ||
                entries.contains(DebugScreenEntries.BIOME)) return entries;
        var visible = new ArrayList<>(entries);
        visible.add(DebugScreenEntries.BIOME);
        return visible;
    }
}
