package hu.kovtamas.echoesofthevoid;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EchoesOfTheVoid implements ModInitializer {
    public static final String MOD_ID = "echoes_of_the_void";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        GardenContent.initialize();
        LensVision.register();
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

    // Only the fresh W/R copy is adjusted, never an old save or the template.
    private static void prepareBasin(ServerPlayer player) {
        var end = player.level();
        if (end.dimension() != Level.END || player.entityTags().contains("echoes.basinReady")) return;
        var pos = HangingCage.center(PeakRoutes.at(-1588,6991));
        if (!end.getBlockState(pos).is(GardenContent.BASIN)) return;
        boolean reward=Boolean.getBoolean("echoes.rewardPreview");
        // W and R share a template. Only W needs the extra combat gear and wildlife for another duel.
        if (!reward) {
            var shield = player.getOffhandItem();
            if (shield.is(Items.SHIELD)) {
                var enchantments = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                shield.enchant(enchantments.getOrThrow(Enchantments.UNBREAKING), 3);
            }
            player.addItem(new ItemStack(Items.GOLDEN_APPLE, 64));
            var rules = end.getGameRules();
            rules.set(GameRules.SPAWN_MONSTERS, false, end.getServer());
            rules.set(GameRules.SPAWN_MOBS, true, end.getServer());
        }
        player.connection.teleport(player.getX(),player.getY(),player.getZ(),0,reward ? 1 : 12);
        player.addTag("echoes.basinReady");
        if (!reward || player.entityTags().contains("echoes.rewardReady")) return;
        if (!TidalBasin.victory(end,pos,1)) return;
        player.addItem(new ItemStack(GardenContent.SHARD,64));
        player.addItem(new ItemStack(GardenContent.LENS));
        player.addTag("echoes.rewardReady");
    }
}
