package hu.kovtamas.echoesofthevoid;

import java.util.UUID;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import static java.lang.Math.*;

/** The echo follows the old coast, anchored to the basin rather than a particular chunk. */
public final class EchoWhale extends Entity {
    private static final ResourceKey<EntityType<?>> KEY=ResourceKey.create(Registries.ENTITY_TYPE,GardenContent.id("echo_whale"));
    static final EntityType<EchoWhale> TYPE=Registry.register(BuiltInRegistries.ENTITY_TYPE,KEY,
            EntityType.Builder.<EchoWhale>of(EchoWhale::new,MobCategory.MISC).sized(7.5f,6f)
            .noSummon().fireImmune().clientTrackingRange(14).updateInterval(2).build(KEY));
    private final InterpolationHandler drift=new InterpolationHandler(this,2);
    private PeakRoutes.Range home;
    private double phase;
    private UUID leaving;
    private int releaseUntil;
    static final int CHARGE = 24, BLOCKED = CHARGE+1, USED = CHARGE+2;
    static final int REST = 3*60*20;
    static final AttachmentType<Long> NEXT_CALL = AttachmentRegistry.create(GardenContent.id("next_whale_call"),
            builder -> builder.persistent(Codec.LONG).copyOnDeath());
    private static final EntityDataAccessor<Integer> CALL = SynchedEntityData.defineId(EchoWhale.class, EntityDataSerializers.INT);
    private int request, journeyTick;
    private WhaleJourney journey;

    private EchoWhale(EntityType<? extends EchoWhale> type, Level level) {
        super(type,level);
        setNoGravity(true);
    }

    static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(end->{
            if(end.dimension()!=Level.END || end.getGameTime()%40!=0) return;
            for(var p:end.players()) {
                var r=PeakRoutes.at(p.getX(),p.getZ());
                if (r==null || r.salt()%3!=0 || r.lane().y()<90) continue;
                var id=new UUID(0x756e646572746964L,r.salt());
                if(end.getEntity(id)!=null) continue;
                double a=(end.getGameTime()%3600)*PI/1800;
                var at=orbit(r,a);
                if(p.distanceToSqr(at)>170*170 || !end.isPositionEntityTicking(BlockPos.containing(at))
                        || !end.getBiome(BlockPos.containing(at)).is(PeakFeature.KEY) || !clear(end,at)) continue;
                var whale=new EchoWhale(TYPE,end);
                whale.home=r;
                whale.setUUID(id);
                whale.phase=a;
                whale.swim();
                whale.setOldPosAndRot();
                end.addFreshEntity(whale);
            }
        });
    }

    // Central passage lies overhead. Seasonal streams are below 26 or above 213 here.
    static Vec3 orbit(PeakRoutes.Range r,double a) {
        var s=r.lane();
        double u=((r.salt()&1)==0?1:-1)*(-79+26*cos(a));
        double v=-156+37*sin(a);
        return new Vec3(r.x()+s.dz()*u+s.dx()*v,45+3.4*sin(2*a+.38),r.z()-s.dx()*u+s.dz()*v);
    }

    static boolean clear(ServerLevel end,Vec3 at) {
        for(var s:FlightWind.nearby(end,at).streams()) {
            double t=s.along(at.x,at.z);
            if(t>=-17 && t<s.length()+17 && abs(at.y+3-s.y())<s.verticalRadius()+7 &&
                    abs(s.across(at.x,at.z)-s.offset(t))<s.radius()+17) return false;
        }
        return true;
    }

    private void swim() {
        var here=orbit(home,phase);
        var delta=orbit(home,phase+.01).subtract(here);
        setYRot((float)toDegrees(atan2(-delta.x,delta.z)));
        setPos(here);
    }

    @Override public void tick() {
        super.tick();
        if(!(level() instanceof ServerLevel end)) {
            drift.interpolate();
            return;
        }
        if(home==null) {discard();return;}
        var passenger=getFirstPassenger();
        if (passenger instanceof ServerPlayer rider) updateCall(end,rider);
        else journey=null;
        Vec3 next;
        if(journey!=null){
            var c=journey.centre();
            WindTides.of(end).sustain(c.x,c.z,journey.birth(),end.getGameTime());
            next=journey.at(journeyTick+1);
        } else next=cruise(end);
        if (isVehicle()) {
            // A player may have built across the route. Wait before carrying a rider into a wall.
            var rider=getFirstPassenger();
            Vec3 ahead=next.add(0,6.1,0);
            if(!end.noCollision(rider,rider.getBoundingBox().move(ahead.subtract(rider.position())))) return;
        }
        if(journey!=null)journeyTick++;
        var step=next.subtract(position());
        if(step.horizontalDistance()>.0001){
            double yaw=toDegrees(atan2(-step.x,step.z));
            setYRot(getYRot()+(float)clamp(IEEEremainder(yaw-getYRot(),360),-3.5,3.5));
        }
        setPos(next);
        for(var p:end.players()) {
            double dy=p.getY()-getBoundingBox().maxY;
            if(p.isSpectator() || dy<-.5 || dy>.48 || abs(p.getX()-getX())>3.9 || abs(p.getZ()-getZ())>3.9) continue;
            if (tickCount<releaseUntil && p.getUUID().equals(leaving)) continue;
            if (!p.isPassenger() && !p.isShiftKeyDown() && !p.getAbilities().flying
                    && p.getKnownMovement().y<=.02 && p.startRiding(this)) {
                p.stopFallFlying();
                updateCall(end,p);
            }
            if(p.getVehicle()!=this)continue;
            p.resetFallDistance();
            var effect=p.getEffect(MobEffects.REGENERATION);
            if(effect==null || (effect.getAmplifier()==0 && effect.getDuration()<45)) {
                p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,180,0,true,false,true));
                end.sendParticles(ParticleTypes.END_ROD,p.getX(),p.getY(),p.getZ(),13,1.3,.32,1.3,.014);
            }
        }
        if(tickCount%6==0)
            end.sendParticles(ParticleTypes.GLOW,getX(),getY()+2,getZ(),2,3,1.5,3,.012);
    }

    // The journey itself spends this ride's call. A new mount still checks the player's saved clock.
    // Keep the remaining seconds visible even on the spent ride. No per-tick timer packets.
    int callState() { return min(USED,entityData.get(CALL)); }
    int restSeconds() {
        int state=entityData.get(CALL);
        return state>=USED ? state-USED : max(0,-state);
    }

    private void updateCall(ServerLevel end, ServerPlayer rider) {
        long now=end.getGameTime();
        long remaining=rider.getAttachedOrElse(NEXT_CALL,0L)-now;
        if(journey!=null) {
            entityData.set(CALL,journeyTick<24 ? CHARGE : USED+(int)max(0,(remaining+19)/20));
        } else if(remaining>0) {
            entityData.set(CALL,-(int)((remaining+19)/20));
        } else if(!rider.getLastClientInput().jump()) {
            request=0;
            entityData.set(CALL,0);
        } else if(request<CHARGE && ++request==CHARGE) {
            journey=WhaleJourney.choose(end,this);
            if(journey==null) {
                entityData.set(CALL,BLOCKED);
                return;
            }
            journeyTick=0;
            rider.setAttached(NEXT_CALL,now+REST);
            entityData.set(CALL,CHARGE);
            end.playSound(null,blockPosition(),GardenContent.WHALE_REPLY,SoundSource.NEUTRAL,1f,1f);
            end.sendParticles(ParticleTypes.END_ROD,getX(),getY()+6,getZ(),24,2.5,.4,2.5,.034);
        } else if(request<CHARGE) entityData.set(CALL,request);
    }

    // Steer back to the moving coastal route. A column can appear over a sleeping whale,
    // so turn the desired path aside instead of despawning or applying player flight physics.
    private Vec3 cruise(ServerLevel end) {
        phase+=PI/1800;
        Vec3 target=orbit(home,phase);
        var winds=FlightWind.nearby(end,position());
        for(var t:winds.thermals()){
            if(t.life().power()<.02)continue;
            double x=t.xAt(target.y),z=t.zAt(target.y);
            double a=target.x-x,b=target.z-z,d=hypot(a,b);
            double limit=t.radius()+6;
            if(d<limit && d>.001)target=new Vec3(x+a*limit/d,target.y,z+b*limit/d);
            double px=getX()-x,pz=getZ()-z,dist=hypot(px,pz);
            if(dist<limit+1 && dist>.01) {
                var radial=new Vec3(px/dist,0,pz/dist);
                double against=target.subtract(position()).dot(radial);
                if(against<0){
                    var tangent=new Vec3(-radial.z,0,radial.x);
                    double direction=target.subtract(position()).dot(tangent)<0?-1:1;
                    target=position().add(tangent.scale(direction*3)).add(radial.scale(max(0,limit-dist)));
                }
            }
        }
        var delta=target.subtract(position());
        Vec3 next=delta.length()<=.165 ? target : position().add(delta.normalize().scale(.165));
        return clear(end,next) ? next : position();
    }

    @Override public Vec3 getPassengerRidingPosition(Entity passenger) {
        return position().add(0,6.1,0);
    }

    @Override protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        leaving=passenger.getUUID();
        releaseUntil=tickCount+100;
        entityData.set(CALL,0);
        request=0;
    }

    @Override public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        // At the centre of a gift leave the rider a clear drop for opening their wings.
        if(journey!=null && journeyTick>=WhaleJourney.ARRIVE) {
            Vec3 dismount=position().lerp(journey.centre(),.52).add(0,6.5,0);
            if(level().noCollision(passenger,passenger.getBoundingBox().move(dismount.subtract(passenger.position()))))
                return dismount;
        }
        return position().add(0,6.5,0);
    }

    // Only the broad back can be landed on. Crossing underneath or flying beside it is safe.
    @Override public boolean canBeCollidedWith(Entity other) {
        return isAlive() && other instanceof Player p && !p.isSpectator() && p.getY()>=getBoundingBox().maxY-.25;
    }
    @Override public InterpolationHandler getInterpolation() {return drift;}
    @Override public boolean hurtServer(ServerLevel level,DamageSource source,float damage) {return false;}
    @Override protected void defineSynchedData(SynchedEntityData.Builder data) {data.define(CALL,0);}
    @Override protected void readAdditionalSaveData(ValueInput input) {
        home=PeakRoutes.at(getX(),getZ());
        phase=input.getDoubleOr("Orbit",0);
        journey=input.read("Journey",WhaleJourney.CODEC).orElse(null);
        journeyTick=input.getIntOr("JourneyTick",0);
    }
    @Override protected void addAdditionalSaveData(ValueOutput output) {
        output.putDouble("Orbit",phase);
        if(journey!=null) {
            output.store("Journey",WhaleJourney.CODEC,journey);
            output.putInt("JourneyTick",journeyTick);
        }
    }
}
