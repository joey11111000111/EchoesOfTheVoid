package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static hu.kovtamas.echoesofthevoid.GardenContent.*;

/** Quiet ground dwellers. Sample occupied chunks so earlier expeditions can meet them too. */
final class PeakSpirit extends PathfinderMob {
    static final EntityType<PeakSpirit> ROE = type("tide_roe", .87f, 1.57f);
    static final EntityType<PeakSpirit> CRAB = type("bell_crab", .94f, .78f);

    private static EntityType<PeakSpirit> type(String path, float width, float height) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id(path));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, EntityType.Builder
                .<PeakSpirit>of(PeakSpirit::new, MobCategory.CREATURE).sized(width, height)
                .clientTrackingRange(8).build(key));
    }

    private PeakSpirit(EntityType<? extends PeakSpirit> type, Level level) {
        super(type, level);
    }

    boolean roe() { return getType() == ROE; }

    // A naturally shed piece can be gathered again after one Minecraft day.
    private long nextShed;
    @Override protected net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        if (hand!=net.minecraft.world.InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty())
            return super.mobInteract(player,hand);
        if (!level().isClientSide() && level().getGameTime()>=nextShed &&
                player.addItem(new net.minecraft.world.item.ItemStack(roe()?ANTLER:SHELL))) {
            nextShed=level().getGameTime()+24000;
        }
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    @Override protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putLong("next_shed",nextShed);
    }
    @Override protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
        super.readAdditionalSaveData(in);
        nextShed=in.getLongOr("next_shed",0);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.3));
        goalSelector.addGoal(2, new TemptGoal(this, 1.05, stack -> stack.is(roe() ? REED.asItem() : SHARD), false));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, .83));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide() && isAlive() && (tickCount+getId())%17 == 0) {
            level().addParticle(roe() ? ParticleTypes.GLOW : ParticleTypes.END_ROD,
                    getRandomX(.7), getY()+getBbHeight()*.85, getRandomZ(.7), 0, .009, 0);
        }
    }

    static void register() {
        FabricDefaultAttributeRegistry.register(ROE, createMobAttributes().add(Attributes.TEMPT_RANGE, 10).add(Attributes.MAX_HEALTH, 14)
                .add(Attributes.MOVEMENT_SPEED, .23).add(Attributes.STEP_HEIGHT, 1));
        FabricDefaultAttributeRegistry.register(CRAB, createMobAttributes().add(Attributes.TEMPT_RANGE, 10).add(Attributes.MAX_HEALTH, 8)
                .add(Attributes.MOVEMENT_SPEED, .15));
        ServerTickEvents.END_LEVEL_TICK.register(end -> {
            if (end.dimension()!=Level.END || end.getGameTime()%60!=0 || !end.getGameRules().get(GameRules.SPAWN_MOBS)) return;
            for (var player : end.players()) {
                if (player.isSpectator() || !end.getBiome(player.blockPosition()).is(PeakFeature.KEY)) continue;
                var cage = HangingCage.site(PeakRoutes.at(player.getX(), player.getZ()), end.getSeed());
                populate(end, player, ROE, cage);
                populate(end, player, CRAB, cage);
            }
        });
    }

    private static void populate(ServerLevel end, ServerPlayer player, EntityType<PeakSpirit> type, BlockPos cage) {
        var around = player.getBoundingBox().inflate(76, 80, 76);
        if (end.getEntitiesOfClass(PeakSpirit.class, around, s -> s.getType()==type).size() >= 5) return;
        var random = end.getRandom();
        var p = new BlockPos.MutableBlockPos();
        for (int attempt=0; attempt<12; attempt++) {
            int x = player.getBlockX()+random.nextInt(99)-49;
            int z = player.getBlockZ()+random.nextInt(99)-49;
            // The deck and ribs use the same stone as natural crab habitats.
            if (HangingCage.occupiesColumn(cage, x, z)) continue;
            var chunk = end.getChunkSource().getChunkNow(x>>4,z>>4);
            if (chunk==null || !end.isPositionEntityTicking(p.set(x,player.getBlockY(),z))) continue;
            int top = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
            boolean surface = type==ROE;
            int first = surface ? top : Math.min(top-6, player.getBlockY()+28);
            int last = surface ? Math.max(90,top-1) : Math.max(30,player.getBlockY()-36);
            for (int y=first; y>=last; y--) {
                var ground = chunk.getBlockState(p.set(x,y,z));
                if (!(ground.is(MOSS) || ground.is(STRAND) || ground.is(NACRE) || ground.is(SHALE)
                        || (!surface && (ground.is(REEF) || ground.is(DEEP))))) continue;
                p.setY(y+1);
                if (!chunk.getBlockState(p).isAir() || !chunk.getBlockState(p.above()).isAir()
                        || !end.getBiome(p).is(PeakFeature.KEY) || end.canSeeSky(p)!=surface
                        || player.distanceToSqr(x+.5,y+1,z+.5)>65*65
                        || end.hasNearbyAlivePlayer(x+.5,y+1,z+.5,20)
                        // Older worlds can have an active basin away from the generated cage.
                        || DuelField.at(end, Vec3.atBottomCenterOf(p)) != null
                        || !end.getEntitiesOfClass(PeakSpirit.class,new AABB(p).inflate(5)).isEmpty()) continue;
                var spirit = new PeakSpirit(type, end);
                spirit.snapTo(x+.5,y+1,z+.5,random.nextFloat()*360,0);
                if (!end.noCollision(spirit) || !end.isUnobstructed(spirit)) continue;
                end.addFreshEntity(spirit);
                return;
            }
        }
    }
}
