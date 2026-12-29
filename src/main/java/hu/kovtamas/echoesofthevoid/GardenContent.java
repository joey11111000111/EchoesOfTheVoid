package hu.kovtamas.echoesofthevoid;

import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

final class GardenContent {
    private static final SoundType SHALE_SOUND = withStep(SoundType.DEEPSLATE, "shale");
    static final Block SHALE = stone("violet_shale", 0, SHALE_SOUND);
    static final Block DEEP = stone("deep_shale", 0, SHALE_SOUND);
    static final Block STRAND = stone("strandstone", 3, withStep(SoundType.DEEPSLATE, "strandstone"));
    static final Block OPAL = stone("frost_opal", 8, SoundType.AMETHYST);
    static final Block GLASS = stone("tideglass", 14, SoundType.AMETHYST);
    static final Block EDDY = block("eddy_glass", EddyGlass::new, BlockBehaviour.Properties.of()
            .noOcclusion().strength(1.2f).sound(SoundType.AMETHYST).lightLevel(s -> 4)
            .isViewBlocking((s,l,p)->false).isSuffocating((s,l,p)->false).isValidSpawn((s,l,p,t)->false));
    static final Block BAR = block("reef_bar", ReefBar::new, BlockBehaviour.Properties.of()
            .noOcclusion().strength(4,12).sound(SoundType.METAL));
    static final Block SEED_OPAL = block("budding_opal", OpalBud::new, BlockBehaviour.Properties.of()
            .sound(SoundType.AMETHYST).strength(1.6f).randomTicks().lightLevel(s -> 9));
    // The hanging pieces yield shards. Only a budding opal can start a new strand.
    static final Gravitite CRYSTAL = Registry.register(BuiltInRegistries.BLOCK, id("gravitite"),
            new Gravitite(BlockBehaviour.Properties.of().noCollision().noOcclusion().strength(.6f)
                    .sound(SoundType.AMETHYST_CLUSTER).pushReaction(PushReaction.DESTROY)
                    .lightLevel(s -> s.getValue(Gravitite.PART)==0 ? 14 : 10)
                    .setId(ResourceKey.create(Registries.BLOCK, id("gravitite")))));
    static final Item SHARD = item("gravitite_shard",Item::new,new Item.Properties());
    static final Item ANTLER = item("tide_antler",Item::new,new Item.Properties());
    static final Item SHELL = item("bell_plate",Item::new,new Item.Properties());
    static final Block EBB = Registry.register(BuiltInRegistries.BLOCK,id("ebb_core"),
            new EbbCore(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK,id("ebb_core")))
            .strength(2,1200).noOcclusion().pushReaction(PushReaction.BLOCK).sound(SoundType.AMETHYST)
            .lightLevel(s->s.getValue(EbbCore.FIELD)>0 ? 12 : 4)));
    static final Item CORE = item("ebb_core",p->new BlockItem(EBB,p),
            new Item.Properties().stacksTo(1).useBlockDescriptionPrefix());
    static final BlockEntityType<EbbCore.Reservoir> RESERVOIR = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            id("ebb_core"), FabricBlockEntityTypeBuilder.create(EbbCore.Reservoir::new,EBB).build());
    static final SoundEvent WHALE_REPLY = Registry.register(BuiltInRegistries.SOUND_EVENT,
            id("whale.reply"), SoundEvent.createVariableRangeEvent(id("whale.reply")));
    static final Block TIDAL_STEP = Registry.register(BuiltInRegistries.BLOCK,id("tidal_step"),
            new TidalStep(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK,id("tidal_step")))
                    .noOcclusion().strength(2,1200).sound(SoundType.AMETHYST).lightLevel(s -> 6)));
    static final Block BASIN = block("tidal_basin",TidalBasin::new,BlockBehaviour.Properties.of().noOcclusion()
            .strength(-1,3600000).pushReaction(PushReaction.BLOCK).sound(SoundType.AMETHYST)
            .lightLevel(s -> s.getValue(TidalBasin.OFFERINGS)==0 ? 8 : 15));
    static final SoundEvent BATTLE_IN_THE_CAGE = Registry.register(BuiltInRegistries.SOUND_EVENT,
            id("music.battle_in_the_cage"), SoundEvent.createVariableRangeEvent(id("music.battle_in_the_cage")));
    static final SoundEvent WIDOW_AWAKENS = Registry.register(BuiltInRegistries.SOUND_EVENT,
            id("widow.awakens"), SoundEvent.createVariableRangeEvent(id("widow.awakens")));
    static final SoundEvent WIDOW_RELEASE = Registry.register(BuiltInRegistries.SOUND_EVENT,
            id("widow.release"), SoundEvent.createVariableRangeEvent(id("widow.release")));
    static final SoundEvent LONGING = Registry.register(BuiltInRegistries.SOUND_EVENT,
            id("music.harp_echoes"), SoundEvent.createVariableRangeEvent(id("music.harp_echoes")));
    static final Block LANTERN = block("harbour_light",HarbourLight::new,BlockBehaviour.Properties.of()
            .sound(SoundType.AMETHYST).strength(1.3f)
            .lightLevel(s -> s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)?15:10));

    private static Block stone(String name, int light, SoundType sound) {
        return block(name, Block::new, BlockBehaviour.Properties.of().strength(1.7f, 6)
                .sound(sound)
                .lightLevel(state -> light));
    }

    private static SoundEvent blockSound(String path) {
        var key = id("block." + path);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, key, SoundEvent.createVariableRangeEvent(key));
    }

    private static SoundType withStep(SoundType base, String material) {
        return new SoundType(base.getVolume(), base.getPitch(), base.getBreakSound(), blockSound(material + ".step"),
                base.getPlaceSound(), base.getHitSound(), base.getFallSound());
    }

    static final SoundEvent UPDRAFT = Registry.register(BuiltInRegistries.SOUND_EVENT,
            id("wind_bloom.rise"), SoundEvent.createVariableRangeEvent(id("wind_bloom.rise")));
    static final Block MOSS = block("mist_moss", Block::new, BlockBehaviour.Properties.of()
            .strength(0.55f).sound(SoundType.MOSS));
    static final Block NACRE = block("nacre", Block::new, BlockBehaviour.Properties.of()
            .strength(1.2f).sound(new SoundType(1, 1, blockSound("nacre.break"), blockSound("nacre.step"),
                    blockSound("nacre.place"), blockSound("nacre.hit"), blockSound("nacre.fall"))));
    static final Block PEARL = block("tide_pearl", Block::new, BlockBehaviour.Properties.of()
            .strength(0.65f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 14));
    static final Block PETAL = block("dusk_petal", Block::new, BlockBehaviour.Properties.of()
            .strength(0.35f).sound(SoundType.AZALEA_LEAVES).lightLevel(state -> 5));
    static final Block REED = block("star_reed", GardenPlant::new, plant().sound(SoundType.FLOWERING_AZALEA));
    static final Block VEIL = block("veil", GardenPlant::new, plant().sound(SoundType.HANGING_ROOTS));
    static final Block BELL = block("shorebell", GardenPlant::new, plant().sound(SoundType.FLOWERING_AZALEA));
    static final Block KELP = block("sky_kelp", GardenPlant::new, plant().sound(SoundType.WEEPING_VINES)
            .lightLevel(s -> s.getValue(GardenPlant.LIT) ? 8 : 0));
    static final Block REEF = block("reefstone", Block::new, BlockBehaviour.Properties.of()
            .strength(1.3f).sound(withStep(SoundType.MOSS, "reefstone")));
    static final Block WELL = block("wind_bloom", WindBloom::new, BlockBehaviour.Properties.of()
            .strength(1.4f).sound(SoundType.AMETHYST).lightLevel(state -> 14));
    static final Block HEART = block("gale_heart", GaleHeart::new, BlockBehaviour.Properties.of()
            .strength(2.0f).sound(SoundType.AMETHYST).lightLevel(state -> state.getValue(GaleHeart.POWER)));
    static final Item GALE_CRYSTAL = item("gale_crystal", Item::new, new Item.Properties());
    static final Item TEARS_DISC = disc("tears_of_the_void");
    static final Item ARENA_DISC = disc("arena");
    static final BlockEntityType<GaleHeart.Core> SPIRE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, id("gale_heart"),
            FabricBlockEntityTypeBuilder.create(GaleHeart.Core::new, HEART).build());
    static final BlockEntityType<WindBloom.Current> CURRENT = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, id("wind_bloom"),
            FabricBlockEntityTypeBuilder.create(WindBloom.Current::new, WELL).build());

    static final Item FILAMENT = item("sky_silk", Item::new, new Item.Properties());
    static final Item LENS = item("echo_lens", Item::new, new Item.Properties().stacksTo(1)
            .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
                    .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, id("echo_lens")))
                    .setDamageOnHurt(false).build()));
    static final Item BOOTS = item("drift_boots", Item::new, new Item.Properties().stacksTo(1).enchantable(15)
            .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.FEET)
                    .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, id("drift")))
                    .setDamageOnHurt(false).build()));

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(EchoesOfTheVoid.MOD_ID, path);
    }

    private static BlockBehaviour.Properties plant() {
        return BlockBehaviour.Properties.of().noCollision().noOcclusion().instabreak()
                .pushReaction(PushReaction.DESTROY).lightLevel(state -> state.getValue(GardenPlant.LIT) ? 13 : 4);
    }

    private static Block block(String path, Function<BlockBehaviour.Properties, Block> factory,
                               BlockBehaviour.Properties properties) {
        var key = ResourceKey.create(Registries.BLOCK, id(path));
        var block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
        item(path, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
        return block;
    }

    private static Item disc(String song) {
        return item("music_disc_" + song, Item::new,
                new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)
                        .jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, id(song))));
    }

    private static Item item(String path, Function<Item.Properties, Item> factory, Item.Properties properties) {
        var key = ResourceKey.create(Registries.ITEM, id(path));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    static void initialize() {
        for (String path : new String[]{"garden.wind", "music.tidelight", "peaks.wind", "music.soundings",
                "music.sea_memory"}) {
            Registry.register(BuiltInRegistries.SOUND_EVENT, id(path), SoundEvent.createVariableRangeEvent(id(path)));
        }
        // Old chunk palettes and item stacks should resolve to the same material.
        BuiltInRegistries.BLOCK.addAlias(id("aetherstone"), id("nacre"));
        BuiltInRegistries.ITEM.addAlias(id("aetherstone"), id("nacre"));
        EbbMenu.register();
        AirStep.register();
        DragonWind.register();
        StrongholdSignal.register();
        WindTides.register();
        GardenFeature.register();
        PeakFeature.register();
        EchoWhale.register();
        PeakSpirit.register();
        Widow.register();
        Shipwright.register();
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("natural_blocks"))).register(out -> {
            for (var block : new Block[]{MOSS, NACRE, PEARL, PETAL, REED, VEIL, WELL, HEART,
                    SHALE, DEEP, STRAND, OPAL, GLASS, EDDY, BAR, SEED_OPAL, BELL, LANTERN, KELP, REEF}) out.accept(block);
            out.accept(SHARD);
            out.accept(GALE_CRYSTAL);
            out.accept(EBB);
        });
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.withDefaultNamespace("tools_and_utilities"))).register(out -> {
            out.accept(FILAMENT);
            out.accept(BOOTS);
            out.accept(LENS);
            out.accept(TEARS_DISC);
            out.accept(ARENA_DISC);
        });
    }

    private GardenContent() {}
}
