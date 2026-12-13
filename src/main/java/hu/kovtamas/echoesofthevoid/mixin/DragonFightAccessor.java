package hu.kovtamas.echoesofthevoid.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.dimension.end.DragonRespawnStage;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EnderDragonFight.class)
public interface DragonFightAccessor {
    @Accessor("exitPortalLocation")
    BlockPos echoesOfTheVoid$exitPortalLocation();

    @Accessor("dragonKilled")
    boolean echoesOfTheVoid$dragonKilled();

    @Accessor("respawnStage")
    DragonRespawnStage echoesOfTheVoid$respawnStage();
}
