package hu.kovtamas.echoesofthevoid;

import java.util.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;

/** A single health pool. Separate living hit volumes let vanilla melee, sweeps and projectiles
 * reach the same moving joints. The durable encounter state belongs to the basin. */
final class Widow extends PathfinderMob {
    static final EntityType<Widow> BODY=type("widow",2.4f,2.1f);
    static final EntityType<Widow> LEG=type("widow_limb",1.55f,2.65f);
    static final EntityType<Widow> HEAD=type("widow_head",2.8f,2.5f);
    static final int RADIUS=44, DEPTH=12;
    static final int HEART=7;
    private static final EntityDataAccessor<BlockPos> HOME=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> FLAGS=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> RETURN_START=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<org.joml.Vector3fc> AIM=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Float> FACING=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> WALL=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> MARK=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.INT);
    private final Widow[] parts=new Widow[7];
    private Widow owner;
    private int slot=HEART, absent, lastHit, markedUntil, balanceUntil, turn, nextLeg, lastPhase=1;
    private ServerBossEvent bar;
    private final Set<UUID> touched=new HashSet<>();
    private final Map<UUID,Integer> rescued=new HashMap<>();
    private int age;
    private Move move=Move.RISE;

    static void register() {
        for(var type:List.of(BODY,LEG,HEAD)) FabricDefaultAttributeRegistry.register(type,
                createMobAttributes().add(Attributes.MAX_HEALTH,380).add(Attributes.KNOCKBACK_RESISTANCE,1)
                        .add(Attributes.MOVEMENT_SPEED,0));
    }
    private static EntityType<Widow> type(String path,float w,float h) {
        ResourceKey<EntityType<?>> key=ResourceKey.create(Registries.ENTITY_TYPE,id(path));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE,key,EntityType.Builder
                .<Widow>of(Widow::new,MobCategory.MISC).sized(w,h).noSave().noSummon()
                .fireImmune().clientTrackingRange(10).updateInterval(1).build(key));
    }
    private Widow(EntityType<? extends Widow> type, Level level) {
        super(type,level);
        noPhysics=true;
        setNoGravity(true);
        setNoAi(true);
        setPersistenceRequired();
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(HOME,BlockPos.ZERO);
        b.define(FLAGS,0);
        b.define(AGE,0);
        b.define(RETURN_START,-1L);
        b.define(AIM,new org.joml.Vector3f());
        b.define(FACING,(float)PI);
        b.define(WALL,0f);
        b.define(MARK,-1);
    }
    @Override public boolean isPushable(){return false;}
    @Override public boolean canBeLeashed(){return false;}
    @Override public boolean canUsePortal(boolean allowPassengers){return false;}
    @Override public void travel(Vec3 input){setDeltaMovement(Vec3.ZERO);}
    @Override public void knockback(double a,double b,double c){}

    static boolean summon(ServerLevel end,BlockPos basin) {
        var origin=basin.south(12).above();
        if(!end.getEntitiesOfClass(Widow.class,new AABB(origin).inflate(90),w->w.getType()==BODY).isEmpty()) return false;
        var w=new Widow(BODY,end);
        w.entityData.set(HOME,origin);
        w.snapTo(w.center().add(0,4.35,5));
        w.bar=new ServerBossEvent(w.getUUID(),w.getName(),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
        if(!end.addFreshEntity(w)) return false;
        w.positionParts(end);
        return true;
    }

    BlockPos origin(){return entityData.get(HOME);}
    Vec3 center(){return Vec3.atBottomCenterOf(origin());}
    Vec3 aim(){return center().add(new Vec3(entityData.get(AIM)));}
    Vec3 heart(){return position().add(0,1.05,0);}
    float angle(){return entityData.get(FACING);}
    float wall(){return entityData.get(WALL);}
    int selected(){return entityData.get(FLAGS)>>8;}
    int marked(){return entityData.get(MARK);}
    int time(){return entityData.get(AGE);}
    Move action(){return Move.ALL[entityData.get(FLAGS)&255];}
    int phase(){return getHealth()>getMaxHealth()*.7?1:getHealth()>getMaxHealth()*.35?2:3;}
    boolean exposed(){return action()==Move.FALL || action()==Move.VEIL || action()==Move.FLOOD;}
    boolean bright(int i){return (action()==Move.STAB && selected()==i && time()<47)
            || (action()==Move.WAVE && time()<31 && i%3==0);}
    long returnStart(){return entityData.get(RETURN_START);}
    boolean finished(){return returnStart()>=0;}
    boolean inside(Player p){return p.isAlive() && !p.isSpectator() && p.level()==level()
            && p.position().subtract(center()).horizontalDistance()<RADIUS && abs(p.getY()-center().y)<56;}
    enum Move {
        RISE, WALK, STAB, WAVE, VEIL, FLOOD, CLIMB, FALL;
        static final Move[] ALL=values();
    }

    // Same skeleton on both sides. Rotate the support plane into the cliff as she climbs.
    record Frame(Vec3 forward,Vec3 side,Vec3 up) {
        Vec3 offset(double x,double y,double z){return side.scale(x).add(up.scale(y)).add(forward.scale(z));}
    }
    Frame frame() {
        double a=angle(), t=wall()*PI*.5;
        return new Frame(new Vec3(sin(a),cos(a)*sin(t),cos(a)*cos(t)),
                new Vec3(cos(a),-sin(a)*sin(t),-sin(a)*cos(t)),new Vec3(0,cos(t),-sin(t)));
    }
    Vec3 foot(int i,Vec3 heart,double clock) {
        int row=i/2, sign=(i&1)==0?-1:1;
        double step=clock*.19+PI*((i+row)%2);
        double stride=action()==Move.WALK || action()==Move.CLIMB?1:0;
        double up=stride*max(0,sin(step))*1.15;
        if(bright(i)) up+=1.2*clamp((24-time())/7.,0,1);
        var f=frame();
        var foot=heart.add(f.offset(sign*(row==1?6.3:4.7),-5.4,(1-row)*4.7+stride*cos(step)));
        foot=new Vec3(foot.x,center().y+(foot.y-center().y)*wall(),foot.z).add(f.up.scale(up));
        if(action()==Move.STAB && i==selected()) {
            double reach=clamp(min((time()-17)/7.,(49-time())/9.),0,1);
            foot=foot.lerp(aim(),reach);
        }
        return foot;
    }
    Vec3 face(Vec3 heart){return heart.add(frame().offset(0,.15,2.65));}

    private void positionParts(ServerLevel end) {
        for(int i=0;i<7;i++) {
            Vec3 pos=i==6?face(heart()).add(0,-1.25,0):foot(i,heart(),end.getGameTime());
            var part=parts[i];
            if(part==null || part.isRemoved()) {
                part=new Widow(i==6?HEAD:LEG,end);
                part.owner=this;
                part.slot=i;
                part.snapTo(pos);
                end.addFreshEntity(part);
                parts[i]=part;
            } else part.setPos(pos);
        }
    }

    @Override public boolean hurtServer(ServerLevel end,DamageSource source,float amount) {
        if(getType()!=BODY) return owner!=null && owner.strike(end,source,amount,slot);
        return strike(end,source,amount,HEART);
    }

    private boolean strike(ServerLevel end,DamageSource source,float damage,int part) {
        if(finished() || isRemoved() || !(source.getEntity() instanceof Player p) || !inside(p)) return false;
        if(part==HEART && !exposed()) return false;
        boolean joint=part<6 && bright(part);
        float scale=part==HEART?2:part==6 || joint?1:phase()==3?.7f:.5f;
        // Let the parent's ordinary damage cooldown handle a sweep across several parts.
        if(!super.hurtServer(end,source,damage*scale)) return false;
        lastHit=tickCount;
        if(finished() || !isAlive()) return true;
        if(joint && tickCount>=balanceUntil && damage>=3) {
            if(marked()!=-1 && marked()!=part && tickCount<=markedUntil) collapse();
            else {
                entityData.set(MARK,part);
                markedUntil=tickCount+230;
                playSound(CHIME,1.6f,1.4f);
            }
        } else if(part==HEART && move==Move.FLOOD) collapse();
        return true;
    }

    private void collapse() {
        entityData.set(MARK,-1);
        balanceUntil=tickCount+185;
        start(Move.FALL,center());
        playSound(SoundEvents.CONDUIT_DEACTIVATE,2,.6f);
    }

    @Override public void die(DamageSource source) {
        // Keep the sea alive during the retreat. No vanilla drops on the killing coordinate.
        if(getType()!=BODY || !(level() instanceof ServerLevel end) || finished()) return;
        var pos=WidowReef.basin(origin());
        if(!TidalBasin.victory(end,pos,TidalBasin.ARRIVAL)) {discard();return;}
        // Freeze the last attack pose, including the target, wall angle and planted feet.
        setHealth(1);
        entityData.set(RETURN_START,end.getGameTime());
        cleanup();
        playSound(SoundEvents.CONDUIT_DEACTIVATE,2,.55f);
    }

    private void cleanup() {
        if(bar!=null) bar.removeAllPlayers();
        for(var part:parts) if(part!=null) part.discard();
    }
    @Override public void onRemoval(RemovalReason reason) {
        cleanup();
        super.onRemoval(reason);
    }
    @Override public void tick() {
        super.tick();
        if(!(level() instanceof ServerLevel end)) return;
        if(getType()!=BODY) {
            if(owner==null || owner.isRemoved() || owner.finished()) discard();
            return;
        }
        if(isRemoved())return;
        if(finished()) {
            long elapsed=end.getGameTime()-returnStart();
            if(elapsed==65) playSound(CHIME,2,.7f);
            if(elapsed==TidalBasin.ARRIVAL && !end.isEmptyBlock(WidowReef.basin(origin()).above())
                    && !end.getBlockState(WidowReef.basin(origin()).above()).is(EBB))
                for(var p:end.players()) if(inside(p)) p.sendOverlayMessage(Component.translatable("echoes.basin.blocked"));
            for(var p:end.players()) if(inside(p)) rescue(end,p);
            if(elapsed>200) discard();
            return;
        }
        if(bar==null || end.getDifficulty()==Difficulty.PEACEFUL ||
                !end.getBlockState(WidowReef.basin(origin())).is(BASIN)) {discard();return;}
        var targets=end.players().stream().filter(this::inside).filter(p->!p.isCreative()).toList();
        for(var p:List.copyOf(bar.getPlayers())) if(!targets.contains(p)) bar.removePlayer(p);
        if(targets.isEmpty()) {
            // Death and the respawn screen must not leave a live attack at the checkpoint.
            if(end.players().stream().anyMatch(p -> !p.isAlive() && p.position().distanceTo(center())<60)
                    || ++absent>=100) discard();
            return;
        }
        entityData.set(AGE,++age);
        absent=0;
        for(var p:targets) {
            bar.addPlayer(p);
            rescue(end,p);
        }
        if(tickCount>markedUntil) entityData.set(MARK,-1);
        if(tickCount-lastHit>320 && tickCount%20==0) heal(2);
        bar.setProgress(getHealth()/getMaxHealth());
        var closest=Collections.min(targets,Comparator.comparingDouble(this::distanceToSqr));
        fight(end,closest,targets);
        positionParts(end);
    }

    private void rescue(ServerLevel end,ServerPlayer p) {
        if(p.getY()>center().y-DEPTH+1.6) {rescued.remove(p.getUUID());return;}
        int n=rescued.merge(p.getUUID(),1,Integer::sum);
        p.resetFallDistance();
        if(n==1) {
            p.playSound(SoundEvents.CONDUIT_ACTIVATE,1,1);
            end.sendParticles(ParticleTypes.END_ROD,p.getX(),p.getY(),p.getZ(),36,1,.25,1,.12);
        }
        if(n<26 && p.getY()>=center().y-DEPTH-.1 && p.position().subtract(center()).horizontalDistance()<RADIUS-2) return;
        var landing=WidowReef.basin(origin()).above().north(3);
        for(int h=0;h<16;h++) {
            var v=Vec3.atBottomCenterOf(landing.above(h));
            if(!end.getBlockState(landing.above(h).below()).isAir() && end.noCollision(p,p.getBoundingBox().move(v.subtract(p.position())))) {
                p.teleportTo(v.x,v.y,v.z);
                p.setDeltaMovement(Vec3.ZERO);
                p.hurtMarked=true;
                rescued.remove(p.getUUID());
                return;
            }
        }
        p.teleportTo(center().x,center().y+1,center().z);
    }

    private void start(Move next,Vec3 target) {
        move=next;
        age=0;
        touched.clear();
        if(move==Move.STAB) nextLeg=1-nextLeg;
        entityData.set(FLAGS,move.ordinal()|(nextLeg<<8));
        entityData.set(AGE,0);
        entityData.set(AIM,target.subtract(center()).toVector3f());
    }

    private void select(ServerPlayer p) {
        Vec3 at=p.position();
        int phase=phase();
        if(phase>lastPhase) {lastPhase=phase;start(Move.FLOOD,center());}
        else {
            int k=turn++%6;
            if(at.subtract(heart()).horizontalDistance()>15 || abs(at.y-center().y)>7) {
                // Reach distant ledges without stretching a physical leg across the whole arena.
                start(Move.CLIMB,at);
                if(k%2==1) start(Move.WAVE,position());
            }
            else if(phase>1 && k==4) start(Move.CLIMB,at);
            else if(phase>1 && k==2) start(Move.VEIL,at);
            else if(k==1 || k==5) start(Move.WAVE,position());
            else start(Move.STAB,at);
        }
        playSound(move==Move.STAB?CHIME:SoundEvents.CONDUIT_AMBIENT_SHORT,2,move==Move.STAB?.73f:.5f);
    }

    static double wave(int t){return (t-25)*.66;}
    double water(){return action()!=Move.FLOOD?-DEPTH:clamp(min((time()-12)*.28,(164-time())*.5)-DEPTH,-DEPTH,3.35);}
    double veilAngle(){return angle()+max(0,time()-26)*.029;}
    private void fight(ServerLevel end,ServerPlayer target,List<ServerPlayer> players) {
        var delta=target.position().subtract(position()).horizontal();
        int phase=phase();
        int t=age;
        switch(move) {
            case RISE -> { if(t>42) start(Move.WALK,center()); }
            case WALK -> {
                double a=atan2(delta.x,delta.z);
                a=angle()+clamp(atan2(sin(a-angle()),cos(a-angle())),-.137,.137);
                entityData.set(FACING,(float)a);
                double speed=.18+.035*phase;
                var step=delta.normalize().scale(clamp(delta.length()-5.8,-speed,speed));
                var next=position().add(step).subtract(center()).horizontal();
                if(next.z>10 && abs(next.x)<17) next=new Vec3(next.x,0,10);
                if(next.length()>21) next=next.normalize().scale(21);
                setPos(center().add(next).add(0,4.35+.18*sin(t*.2),0));
                if(t>46-9*phase && (delta.length()<10 || t>76)) select(target);
            }
            case STAB -> {
                if(t==24 || phase==3 && t==53) {
                    var q=aim();
                    playSound(SoundEvents.CONDUIT_ATTACK_TARGET,2,.62f);
                    end.sendParticles(ParticleTypes.END_ROD,q.x,q.y+.12,q.z,20,1,.13,1,.08);
                    for(var p:players) if(p.position().distanceTo(q)<(t==24?2.75:3.1)) hit(end,p,t==24?30:23);
                }
                if(t>(phase==3?62:49)) start(Move.WALK,center());
            }
            case WAVE -> {
                if(t==25) playSound(SoundEvents.WARDEN_HEARTBEAT,2,.65f);
                if(phase==3 && t==62) touched.clear();
                double front=wave(phase==3 && t>=62?124-t:t);
                for(var p:players) {
                    double r=p.position().subtract(aim()).horizontalDistance();
                    if(t>=25 && abs(r-front)<.76 && (p.onGround() || p.getY()<center().y+.8)
                            && touched.add(p.getUUID())) {
                        // A pulse arrives through the ground. Jumping also works behind cover.
                        p.hurtServer(end,damageSources().indirectMagic(this,this),12);
                    }
                }
                if(t>(phase==3?99:75)) start(Move.WALK,center());
            }
            case VEIL -> {
                for(var p:players) {
                    var v=p.position().subtract(heart());
                    double gap=abs(sin(1.5*(atan2(v.x,v.z)-veilAngle())));
                    if(t>26 && v.horizontalDistance()<26 && abs(v.y)<11 && (gap<.28 || v.horizontalDistance()<2)) {
                        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS,16,1));
                        if(t%15==0) hit(end,p,21);
                    }
                }
                if(t>108) start(Move.WALK,center());
            }
            case CLIMB -> {
                // Reach the face of the natural bridge, transfer weight onto the wall, then descend.
                double f=clamp(min((t-34)/31.,(133-t)/32.),0,1);
                var base=center().add(0,4.35+6*f,12-3.4*f);
                setPos(position().lerp(base,clamp(1./max(1,35-t),0,1)));
                entityData.set(WALL,(float)f);
                entityData.set(FACING,(float)(PI*clamp((t-58)/22.,0,1)));
                if(t==64) {
                    entityData.set(AIM,target.position().subtract(center()).toVector3f());
                    playSound(CHIME,2,.61f);
                }
                if(t==88 || t==120) {
                    var q=aim();
                    end.sendParticles(ParticleTypes.END_ROD,q.x,q.y+.12,q.z,44,1,.65,1,.13);
                    for(var p:players) if(p.position().distanceTo(q)<3.6)
                        p.hurtServer(end,damageSources().indirectMagic(this,this),t==88?17:13);
                }
                if(t>133) start(Move.WALK,center());
            }
            case FLOOD -> {
                if(t==12) playSound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE,2,.5f);
                for(var p:players) if(p.getEyeY()<center().y+water()) {
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS,12,0));
                    if(t%4==0) end.sendParticles(ParticleTypes.BUBBLE_POP,p.getX(),p.getEyeY(),p.getZ(),8,1,.62,1,.02);
                    if(t>=85 && t%20==5) p.hurtServer(end,damageSources().indirectMagic(this,this),9);
                }
                if(t>=164) collapse();
            }
            case FALL -> {
                setPos(position().lerp(new Vec3(getX(),center().y+(t<86?.5:4.35),getZ()),.24));
                if(t>98) start(Move.WALK,center());
            }
        }
    }
    private void hit(ServerLevel end,ServerPlayer p,float power) {
        p.hurtServer(end,damageSources().mobAttack(this),power);
    }
}
