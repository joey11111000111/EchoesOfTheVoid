package hu.kovtamas.echoesofthevoid;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EchoesOfTheVoid implements ModInitializer {
    public static final String MOD_ID = "echoes_of_the_void";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        GardenContent.initialize();
        // Only the world selected by Play.bat gets the full crafting book, including old saves.
        String preview = System.getProperty("echoes.previewWorld");
        if (preview != null) ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (!server.getWorldPath(LevelResource.ROOT).normalize().getFileName().toString().equals(preview)) return;
            if (preview.startsWith("DeepWidow-") || preview.startsWith("EbbReward-"))
                prepareBasin(handler.getPlayer());
            handler.getPlayer().awardRecipes(server.getRecipeManager().getRecipes().stream()
                    .filter(r -> r.id().identifier().getNamespace().equals(MOD_ID) && r.value() instanceof CraftingRecipe)
                    .toList());
        });
        LOGGER.info("Echoes of the Void initialized");
    }

    // Upgrade only the fresh W/R copy of a pre-dais template. Leave the template untouched.
    private static void prepareBasin(ServerPlayer player) {
        var end = player.level();
        if (end.dimension() != Level.END || player.entityTags().contains("echoes.basinReady")) return;
        var pos = WidowReef.basin(WidowReef.center(PeakRoutes.at(-1588,6991)));
        var old = end.getBlockState(pos.below());
        if (old.is(GardenContent.BASIN) && end.isEmptyBlock(pos)) {
            end.setBlockAndUpdate(pos,old);
            end.setBlockAndUpdate(pos.below(),GardenContent.OPAL.defaultBlockState());
            for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
                var tile=TidalStep.at(x,z);
                var at=pos.offset(x,0,z);
                if(tile!=null && end.isEmptyBlock(at)) end.setBlockAndUpdate(at,tile);
            }
        }
        if (!end.getBlockState(pos).is(GardenContent.BASIN)) return;
        boolean reward=Boolean.getBoolean("echoes.rewardPreview");
        player.connection.teleport(player.getX(),player.getY(),player.getZ(),0,reward ? 1 : 12);
        player.addTag("echoes.basinReady");
        if (!reward || player.entityTags().contains("echoes.rewardReady")) return;
        if (!TidalBasin.victory(end,pos,1)) return;
        player.addItem(new ItemStack(GardenContent.SHARD,64));
        player.addItem(new ItemStack(GardenContent.LENS));
        player.addTag("echoes.rewardReady");
    }
}
