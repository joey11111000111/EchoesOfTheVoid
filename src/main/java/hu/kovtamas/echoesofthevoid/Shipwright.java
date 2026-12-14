package hu.kovtamas.echoesofthevoid;

import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import static hu.kovtamas.echoesofthevoid.GardenContent.*;

/** The three echoes repeat their last shift at fixed workstations. They own no items. */
final class Shipwright extends Entity {
    private static final ResourceKey<EntityType<?>> KEY=ResourceKey.create(Registries.ENTITY_TYPE,id("shipwright"));
    static final EntityType<Shipwright> TYPE=Registry.register(BuiltInRegistries.ENTITY_TYPE,KEY,
            EntityType.Builder.<Shipwright>of(Shipwright::new,MobCategory.MISC).sized(.65f,1.92f)
                    .noSave().noSummon().fireImmune().clientTrackingRange(7).build(KEY));

    private Shipwright(EntityType<? extends Shipwright> type, Level level) {
        super(type,level);
        setNoGravity(true);
    }

    static void register() {
        MendingMenu.register();
        ServerTickEvents.END_LEVEL_TICK.register(end -> {
            if(end.dimension()!=Level.END || end.getGameTime()%40!=0 || !end.getGameRules().get(GameRules.SPAWN_MOBS)) return;
            for(var p:end.players()) {
                var range=PeakRoutes.at(p.getX(),p.getZ());
                if(range==null) continue;
                var mast=Shipyard.station(range,48,172,100);
                if(p.distanceToSqr(Vec3.atCenterOf(mast))>112*112 || !end.isLoaded(mast)) continue;
                for(int y=70;y<=83;y++) {
                    if(!end.getBlockState(mast.atY(y+28)).is(PEARL)
                            || !end.getBlockState(mast.atY(y+27)).is(Blocks.PURPUR_PILLAR)) continue;
                    work(end,range,0,52,186,y);
                    work(end,range,1,39,161,y);
                    work(end,range,2,58,172,y+4);
                    break;
                }
            }
        });
    }

    private static void work(ServerLevel end, PeakRoutes.Range range, int index, int dock, int t, int y) {
        var uuid=new UUID(0x7368697077726900L+index,range.salt());
        if(end.getEntity(uuid)!=null) return;
        var floor=Shipyard.station(range,dock,t,y);
        if(!end.isPositionEntityTicking(floor) || !end.getBiome(floor).is(PeakFeature.KEY) || !workFloor(end,floor)) return;
        var spirit=new Shipwright(TYPE,end);
        spirit.setUUID(uuid);
        var target=Shipyard.station(range,48,172,y);
        float yaw=(float)Math.toDegrees(Math.atan2(floor.getX()-target.getX(),target.getZ()-floor.getZ()));
        spirit.snapTo(floor.getX()+.5,y+1,floor.getZ()+.5,yaw,0);
        spirit.setOldPosAndRot();
        if(end.noCollision(spirit)) end.addFreshEntity(spirit);
    }

    private static boolean workFloor(Level level, BlockPos floor) {
        var block=level.getBlockState(floor);
        return block.is(NACRE) || block.is(Blocks.PURPUR_BLOCK) || block.is(Blocks.PURPUR_PILLAR)
                || block.is(Blocks.END_STONE_BRICKS);
    }

    @Override public void tick() {
        super.tick();
        if(level().isClientSide()) {
            if((tickCount+getId())%23==0)
                level().addParticle(ParticleTypes.GLOW,getRandomX(.7),getY()+.25,getRandomZ(.7),0,.02,0);
        } else if(tickCount%40==0 && (!workFloor(level(),blockPosition().below()) || !level().noCollision(this))) discard();
    }

    @Override public InteractionResult interact(Player player, InteractionHand hand, Vec3 point) {
        if(player.isSpectator()) return InteractionResult.PASS;
        if(player instanceof ServerPlayer visitor) MendingMenu.open(visitor,this);
        return InteractionResult.SUCCESS;
    }

    @Override public boolean isPickable() { return isAlive(); }
    @Override public boolean isAttackable() { return false; }
    @Override public boolean hurtServer(ServerLevel end, DamageSource source, float damage) { return false; }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data) {}
    @Override protected void readAdditionalSaveData(ValueInput input) {}
    @Override protected void addAdditionalSaveData(ValueOutput output) {}
}
