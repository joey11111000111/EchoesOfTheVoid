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
            if (Boolean.getBoolean("echoes.rewardPreview")) prepareReward(handler.getPlayer());
            handler.getPlayer().awardRecipes(server.getRecipeManager().getRecipes().stream()
                    .filter(r -> r.id().identifier().getNamespace().equals(MOD_ID) && r.value() instanceof CraftingRecipe)
                    .toList());
        });
        LOGGER.info("Echoes of the Void initialized");
    }

    // Only the fresh R copy changes. Claiming the Core still uses the normal basin interaction.
    private static void prepareReward(ServerPlayer player) {
        var end = player.level();
        if (end.dimension() != Level.END || player.entityTags().contains("echoes.rewardReady")) return;
        var pos = WidowReef.basin(WidowReef.center(PeakRoutes.at(-1588,6991)));
        var state = end.getBlockState(pos);
        if (!state.is(GardenContent.BASIN) || state.getValue(TidalBasin.OFFERINGS) != TidalBasin.READY) return;
        if (!end.setBlockAndUpdate(pos, state.setValue(TidalBasin.OFFERINGS, TidalBasin.WON))) return;
        player.addItem(new ItemStack(GardenContent.SHARD,64));
        player.addItem(new ItemStack(GardenContent.LENS));
        player.addTag("echoes.rewardReady");
    }
}
