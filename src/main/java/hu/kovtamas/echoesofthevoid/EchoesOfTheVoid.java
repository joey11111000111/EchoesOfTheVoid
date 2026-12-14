package hu.kovtamas.echoesofthevoid;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.item.crafting.CraftingRecipe;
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
            handler.getPlayer().awardRecipes(server.getRecipeManager().getRecipes().stream()
                    .filter(r -> r.id().identifier().getNamespace().equals(MOD_ID) && r.value() instanceof CraftingRecipe)
                    .toList());
        });
        LOGGER.info("Echoes of the Void initialized");
    }
}
