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
import static hu.kovtamas.echoesofthevoid.WidowCombat.*;

/** A single hittable duellist. Only the basin persists. Guards live exactly as long as their summoner. */
final class Widow extends PathfinderMob {
    static final EntityType<Widow> BODY=type("widow",1.55f,3.15f);
    static final EntityType<Widow> GUARD=type("silent_guard",.8f,1.95f);
    private static final EntityDataAccessor<BlockPos> HOME=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> MOVE=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> RETURN=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.LONG);
    private static final EntityDataAccessor<org.joml.Vector3fc> AIM=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Float> FACING=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> LIFT=SynchedEntityData.defineId(Widow.class,EntityDataSerializers.BOOLEAN);
    private static final List<EntityDataAccessor<org.joml.Vector3fc>> IMPACTS=new ArrayList<>(SPEARS);
    static {
        for(int i=0;i<SPEARS;i++) IMPACTS.add(SynchedEntityData.defineId(Widow.class,EntityDataSerializers.VECTOR3));
    }
    enum Move {
        RISE, STALK, LUNGE, SWEEP, RECOVER, ASCEND, SALVO, PLUNGE, RALLY, RELEASE, EMERGE, STRIKE;
        static final Move[] ALL=values();
    }

    private DuelField field;
    private Widow owner;
    private ServerBossEvent bar;
    private final List<Widow> guards=new ArrayList<>(GUARD_LIMIT);
    private final Set<UUID> touched=new HashSet<>();
    private final Map<ServerPlayer,Vec3> fighters=new LinkedHashMap<>();
    private int turn;
    private boolean called;

    static void register() {
        DuelField.register();
        for(var type:List.of(BODY,GUARD)) FabricDefaultAttributeRegistry.register(type,
                createMobAttributes().add(Attributes.MAX_HEALTH,type==BODY?380:18)
                        .add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.MOVEMENT_SPEED,0));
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
        b.define(MOVE,0);
        b.define(START,0L);
        b.define(RETURN,-1L);
        b.define(AIM,new org.joml.Vector3f());
        b.define(FACING,(float)PI);
        b.define(LIFT,false);
        for(var point:IMPACTS) b.define(point,new org.joml.Vector3f());
    }
    @Override public boolean isPushable(){return false;}
    @Override public boolean canBeLeashed(){return false;}
    @Override public boolean canUsePortal(boolean allowPassengers){return false;}
    @Override public void travel(Vec3 input){setDeltaMovement(Vec3.ZERO);}
    @Override public void knockback(double a,double b,double c){}

    BlockPos basin(){return entityData.get(HOME);}
    Vec3 center(){return Vec3.atBottomCenterOf(basin());}
    Vec3 aim(){return center().add(new Vec3(entityData.get(AIM)));}
    float angle(){return entityData.get(FACING);}
    int time(){return (int)(level().getGameTime()-entityData.get(START));}
    Move action(){return Move.ALL[entityData.get(MOVE)];}
    long returnStart(){return entityData.get(RETURN);}
    boolean finished(){return returnStart()>=0;}
    boolean aerial(){return entityData.get(LIFT);}
    boolean inside(Player p){return field!=null && p.level()==level() && field.contains(p.position());}

    static boolean summon(ServerLevel end,BlockPos basin) {
        if(!end.getEntitiesOfClass(Widow.class,new AABB(basin).inflate(48),w->w.getType()==BODY).isEmpty()) return false;
        var w=new Widow(BODY,end);
        w.entityData.set(HOME,basin.immutable());
        w.snapTo(transitionPosition(w.center(),w.center(),0,true));
        w.start(Move.RISE,w.center());
        w.field=new DuelField(basin);
        for(var p:end.players()) if(w.inside(p) && p.isAlive() && !p.isSpectator() && !p.isCreative()) {
            w.fighters.put(p,p.position());
        }
        if(w.fighters.isEmpty() || !end.addFreshEntity(w)) return false;
        w.bar=new ServerBossEvent(w.getUUID(),w.getName(),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
        w.field.open(end);
        w.playSound(WIDOW_AWAKENS,2.5f,1);
        for(var p:w.fighters.keySet()) {
            p.stopRiding();
            w.bar.addPlayer(p);
        }
        return true;
    }

    void releaseField() {
        if(field!=null) {
            field.close(level());
            field=null;
        }
    }

    private void dismiss() {
        for(var guard:guards) guard.discard();
        guards.clear();
    }
    private void cleanup() {
        releaseField();
        if(bar!=null) bar.removeAllPlayers();
        dismiss();
        fighters.clear();
    }
    @Override public void onRemoval(RemovalReason reason) {
        cleanup();
        super.onRemoval(reason);
    }
    @Override public boolean hurtServer(ServerLevel end,DamageSource source,float damage) {
        var master=getType()==BODY?this:owner;
        if(master==null || master.finished() || !(source.getEntity() instanceof ServerPlayer p)
                || !master.fighters.containsKey(p) || !master.inside(p) || action()==Move.EMERGE
                || action()==Move.RISE || action()==Move.RELEASE) return false;
        return super.hurtServer(end,source,action()==Move.RECOVER?damage*1.35f:damage);
    }
    @Override public void die(DamageSource source) {
        if(!(level() instanceof ServerLevel end) || finished()) return;
        if(getType()==GUARD) {
            end.sendParticles(ParticleTypes.END_ROD,getX(),getY()+1,getZ(),12,.25,.6,.25,.04);
            discard();
            return;
        }
        if(!TidalBasin.victory(end,basin(),TidalBasin.ARRIVAL)) {discard();return;}
        setHealth(1);
        entityData.set(RETURN,end.getGameTime());
        // Old reefs and decks altered before a duel can have a hole under the temporary floor.
        for(var p:fighters.keySet()) if(p.isAlive() && inside(p)) {
            p.resetFallDistance();
            if(returnFromGap(end,p) || p.onGround()) continue;
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.SLOW_FALLING,140,0,false,false));
        }
        cleanup();
        playSound(SoundEvents.CONDUIT_DEACTIVATE,2,.55f);
    }

    private boolean returnFromGap(ServerLevel end,ServerPlayer p) {
        var floor=p.blockPosition().atY(basin().getY()-1);
        for(int y=0;y<=1;y++) {
            var pos=floor.above(y);
            if(!end.getBlockState(pos).getCollisionShape(end,pos).isEmpty()) return false;
        }
        // Check a few spots just outside the dais. Never replace a player's construction.
        for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var pos=basin().relative(side,3);
            for(int y=0;y<=1;y++) {
                var landing=pos.above(y);
                if(end.getBlockState(landing.below()).getCollisionShape(end,landing.below()).isEmpty()) continue;
                var point=Vec3.atBottomCenterOf(landing);
                if(!end.noCollision(p,p.getBoundingBox().move(point.subtract(p.position())))) continue;
                p.teleportTo(point.x,point.y,point.z);
                p.setDeltaMovement(Vec3.ZERO);
                p.hurtMarked=true;
                return true;
            }
        }
        return false;
    }

    @Override public void tick() {
        super.tick();
        if(isRemoved()) return;
        if(!(level() instanceof ServerLevel end)) {
            if(getType()==BODY && basin().getY()>0) {
                if(finished()) releaseField();
                else {
                    if(field==null) {
                        field=new DuelField(basin());
                        field.open(level());
                    }
                    field.flight=aerial();
                }
            }
            return;
        }
        if(getType()==GUARD) {
            if(owner==null || owner.isRemoved() || owner.finished() || owner.fighters.isEmpty()) discard();
            else guard(end,owner.closest(position()));
            return;
        }
        if(finished()) {
            long elapsed=end.getGameTime()-returnStart();
            if(elapsed==TidalBasin.ARRIVAL+1 && end.getBlockState(basin()).is(BASIN)
                    && end.getBlockState(basin()).getValue(TidalBasin.OFFERINGS)==TidalBasin.WON)
                for(var p:end.players()) if(p.position().distanceToSqr(center())<900)
                    p.sendOverlayMessage(Component.translatable("echoes.basin.blocked"));
            if(elapsed>170) discard();
            return;
        }
        if(bar==null || end.getDifficulty()==Difficulty.PEACEFUL || !end.getBlockState(basin()).is(BASIN)) {
            discard();
            return;
        }
        for(var it=fighters.entrySet().iterator();it.hasNext();) {
            var entry=it.next();
            var p=entry.getKey();
            if(p.isRemoved() || p.hasDisconnected() || !p.isAlive() || p.level()!=end || p.isSpectator() || p.isCreative()) {
                bar.removePlayer(p);
                it.remove();
            } else if(inside(p)) {
                entry.setValue(p.position());
            } else {
                // A vehicle or another mod may bypass normal player collision.
                var back=entry.getValue();
                p.stopRiding();
                p.connection.teleport(back.x,back.y,back.z,p.getYRot(),p.getXRot());
                p.resetFallDistance();
            }
        }
        if(fighters.isEmpty()) {discard();return;}
        bar.setProgress(getHealth()/getMaxHealth());
        if(!aerial() && action()!=Move.RELEASE && getHealth()<=getMaxHealth()*.25) {
            dismiss();
            start(Move.RELEASE,position());
            playSound(WIDOW_RELEASE,2.5f,1);
        }
        fight(end,closest(position()));
    }

    private ServerPlayer closest(Vec3 point) {
        ServerPlayer best=null;
        double d=Double.MAX_VALUE;
        for(var p:fighters.keySet()) {
            double dist=point.distanceToSqr(p.position());
            if(dist<d) {d=dist;best=p;}
        }
        return best;
    }
    private void start(Move move,Vec3 goal) {
        entityData.set(START,level().getGameTime());
        entityData.set(MOVE,move.ordinal());
        entityData.set(AIM,goal.subtract(center()).toVector3f());
        // Zero height is reserved for pending shots. Client time can run ahead of a lock packet.
        if(move==Move.SALVO) for(var point:IMPACTS) entityData.set(point,new org.joml.Vector3f());
        touched.clear();
    }
    private void look(Vec3 target) {
        var d=target.subtract(position());
        entityData.set(FACING,(float)atan2(d.x,d.z));
    }
    private Vec3 bound(Vec3 point) {
        var local=point.subtract(center());
        double scale=min(1,18/max(.001,local.horizontalDistance()));
        return center().add(local.x*scale,clamp(local.y,.14,14),local.z*scale);
    }
    private void glide(Vec3 goal,double speed) {
        var d=bound(goal).subtract(position());
        setPos(position().add(d.scale(min(1,speed/max(.001,d.length())))));
    }
    private void blow(ServerLevel end,ServerPlayer p,float power) {
        p.hurtServer(end,damageSources().mobAttack(this),power);
    }
    private void callGuards(ServerLevel end) {
        guards.removeIf(Entity::isRemoved);
        int n=reinforcements(fighters.size(),guards.size());
        if(n==0) return;
        for(int i=0;i<n;i++) {
            double a=turn*.6+2*PI*i/n;
            var w=new Widow(GUARD,end);
            w.owner=this;
            w.entityData.set(HOME,basin());
            w.snapTo(center().add(12*sin(a),-3.1,12*cos(a)));
            w.start(Move.EMERGE,w.position());
            if(end.addFreshEntity(w)) guards.add(w);
        }
        playSound(SoundEvents.CONDUIT_ACTIVATE,2,.7f);
    }

    private void stepGuard(Vec3 goal,boolean striking) {
        var next=guardStep(position(),goal,striking);
        var c=center();
        var local=next.subtract(c);
        double radius=local.horizontalDistance();
        double y=radius<1.15?1:radius<2.45?.5:0;
        double scale=min(1,(DuelField.R-.4)/max(.001,radius));
        setPos(c.x+local.x*scale,c.y+y,c.z+local.z*scale);
    }

    private void guard(ServerLevel end,ServerPlayer p) {
        int t=time();
        if(action()==Move.EMERGE) {
            setPos(aim().add(0,3.1*min(1,t/32.),0));
            if(t>=32) start(Move.STALK,p.position());
            return;
        }
        if(action()==Move.STRIKE) {
            if(t>=SLASH-3 && t<=SLASH) stepGuard(aim(),true);
            if(t==SLASH) {
                for(var fighter:owner.fighters.keySet())
                    if(fighter.position().distanceToSqr(aim())<BLADE_REACH*BLADE_REACH && distanceToSqr(fighter)<9)
                        blow(end,fighter,12);
            }
            if(t>=RESET) start(Move.STALK,p.position());
            return;
        }
        var goal=guardTarget(p.position(),p.getKnownMovement());
        look(goal);
        stepGuard(goal,false);
        if(distanceToSqr(p)<2.6*2.6 && position().distanceToSqr(goal)<3.35*3.35)
            start(Move.STRIKE,goal);
    }

    Vec3 spearOrigin(int i) {
        double a=angle()+(i-2)*.61;
        return position().add(3.2*sin(a),2.6-.42*abs(i-2),3.2*cos(a));
    }
    Vec3 spearGoal(int i) {
        return center().add(new Vec3(entityData.get(IMPACTS.get(i))));
    }
    boolean locked(int i) {return entityData.get(IMPACTS.get(i)).y()>0;}
    static double wave(int t){return (t-32)*.68;}
    private void fight(ServerLevel end,ServerPlayer target) {
        int t=time();
        var c=center();
        var q=target.position();
        var players=fighters.keySet();
        switch(action()) {
            case RISE, RELEASE -> {
                boolean opening=action()==Move.RISE;
                setPos(transitionPosition(c,aim(),t,opening));
                look(q);
                if(!opening && t==BREAK) {
                    entityData.set(LIFT,true);
                    field.flight=true;
                    for(var p:players) p.sendOverlayMessage(Component.translatable("echoes.basin.lift"));
                }
                if(t>=(opening?AWAKEN:ASCENSION)) start(Move.STALK,q);
            }
            case STALK -> {
                look(q);
                boolean high=aerial();
                var delta=q.subtract(position()).horizontal();
                double length=delta.length();
                var dir=delta.normalize();
                double side=(turn%2==0?1:-1)*.16;
                var step=dir.scale(clamp(length-2.6,-.26,high?.44:.31)).add(side*dir.z,0,-side*dir.x);
                double height=high?q.y-.3:c.y+.34;
                glide(new Vec3(getX()+step.x,height+.18*sin(t*.17),getZ()+step.z),high?.53:.36);
                if(t<(high?16:27)) break;
                if(!high && getHealth()<=getMaxHealth()*.65 && !called) {
                    called=true;
                    start(Move.RALLY,c);
                } else if(turn++%3==2) {
                    start(Move.ASCEND,bound(c.add(8*sin(turn),high?min(14,q.y-c.y+4):10,8*cos(turn))));
                } else if(length<4 && turn%3==2 && abs(q.y-getY())<2) {
                    start(Move.SWEEP,position());
                } else {
                    var pass=q.add(dir.scale(7));
                    start(Move.LUNGE,bound(new Vec3(pass.x,q.y+.12,pass.z)));
                    playSound(SoundEvents.CONDUIT_ATTACK_TARGET,2,.8f);
                }
            }
            case LUNGE -> {
                int windup=aerial()?14:21;
                if(t<windup) break;
                var from=position().add(0,1.15,0);
                glide(aim(),aerial()?2.45:2.05);
                var segment=position().add(0,1.15,0).subtract(from);
                for(var p:players) {
                    var point=p.position().add(0,.9,0);
                    var along=clamp(point.subtract(from).dot(segment)/max(.001,segment.lengthSqr()),0,1);
                    if(point.distanceToSqr(from.add(segment.scale(along)))<3.1 && touched.add(p.getUUID())) blow(end,p,31);
                }
                if(position().distanceToSqr(aim())<.05 || t>=windup+21) {
                    boolean stuck=touched.isEmpty() && position().subtract(c).horizontalDistance()>17.5;
                    if(stuck) playSound(SoundEvents.ANVIL_LAND,.75f,1.4f);
                    start(Move.RECOVER,position().add(0,stuck?1:0,0));
                }
            }
            case SWEEP -> {
                if(t==18) {
                    playSound(SoundEvents.PLAYER_ATTACK_SWEEP,2,.65f);
                    for(var p:players) {
                        var v=p.position().subtract(position());
                        if(v.horizontalDistance()<4.9 && v.y<.61 && v.y> -1.9) blow(end,p,26);
                    }
                }
                if(t>27) start(Move.STALK,q);
            }
            case RECOVER -> {
                if(t>(aim().y>getY()+.5?38:14)) start(Move.STALK,q);
            }
            case RALLY, ASCEND -> {
                look(q);
                boolean rally=action()==Move.RALLY;
                glide(rally?c.add(0,10,0):aim(),.57);
                if(rally && t==12) callGuards(end);
                if(t>=32) start(Move.SALVO,q);
            }
            case SALVO -> {
                for(int i=0;i<SPEARS;i++) {
                    if(t==lock(i)) entityData.set(IMPACTS.get(i),
                            intercept(i,q.subtract(c),target.getKnownMovement(),angle(),aerial()).toVector3f());
                    if(t!=impact(i)) continue;
                    var dest=spearGoal(i);
                    for(var p:players) if(p.position().add(0,.8,0).distanceToSqr(dest)<HIT_SQUARED) blow(end,p,21);
                    end.sendParticles(ParticleTypes.END_ROD,dest.x,dest.y,dest.z,10,.4,.5,.4,.04);
                    playSound(SoundEvents.TRIDENT_HIT,1,1.4f);
                }
                if(t>=impact(SPEARS-1)+3) {
                    look(q);
                    start(Move.PLUNGE,bound(new Vec3(q.x,aerial()?q.y:c.y+.2,q.z)));
                }
            }
            case PLUNGE -> {
                if(t>=20 && t<=32) setPos(position().lerp(aim(),1./(33-t)));
                if(t==32) {
                    playSound(SoundEvents.WARDEN_HEARTBEAT,2,.65f);
                    for(var p:players) if(p.position().distanceToSqr(aim())<10 && touched.add(p.getUUID())) blow(end,p,34);
                }
                if(t>32) for(var p:players) {
                    var v=p.position().subtract(aim());
                    if(abs(v.y)<.8 && abs(v.horizontalDistance()-wave(t))<.7 && p.isAlive() && touched.add(p.getUUID()))
                        blow(end,p,19);
                }
                if(t>=74) {
                    if(!aerial() && called) callGuards(end);
                    start(Move.STALK,q);
                }
            }
            default -> throw new IllegalStateException("Guard action on duellist");
        }
    }
}
