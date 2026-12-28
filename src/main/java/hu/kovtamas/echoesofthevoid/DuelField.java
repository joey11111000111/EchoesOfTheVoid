package hu.kovtamas.echoesofthevoid;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import static java.lang.Math.*;

/** The shell belongs to the duel, independently of any blocks placed or removed before the summons. */
public final class DuelField {
    private static final ThreadLocal<Map<Level,FieldIndex<DuelField>>> ACTIVE=ThreadLocal.withInitial(WeakHashMap::new);
    static final double R=CagePlan.LIMIT, HEIGHT=17;
    private final BlockPos key;
    final Vec3 center;
    boolean flight;

    DuelField(BlockPos pos) {
        key=pos.immutable();
        center=Vec3.atBottomCenterOf(pos);
    }

    void open(Level level) {
        ACTIVE.get().computeIfAbsent(level,l->new FieldIndex<>(f->26)).put(key,this);
    }

    void close(Level level) {
        var index=ACTIVE.get().get(level);
        if(index!=null && index.get(key)==this) {
            index.remove(key);
            if(index.all().isEmpty()) ACTIVE.get().remove(level);
        }
    }

    boolean contains(Vec3 pos) {
        double x=pos.x-center.x,z=pos.z-center.z;
        return pos.y>=center.y-.001 && pos.y<=center.y+HEIGHT+.001 && x*x+z*z<=R*R+.001;
    }

    static DuelField at(Level level,Vec3 pos) {
        if(level.dimension()!=Level.END) return null;
        var index=ACTIVE.get().get(level);
        if(index!=null) for(var field:index.at(pos)) if(field.contains(pos)) return field;
        return null;
    }

    static boolean lift(Player player) {
        var field=at(player.level(),player.position());
        return field!=null ? field.flight : EbbCore.contains(player);
    }

    public static void shieldBlocks(Level level,java.util.List<BlockPos> blocks) {
        if(level.dimension()==Level.END && ACTIVE.get().containsKey(level))
            blocks.removeIf(pos->protectedBlock(level,pos));
    }

    private static boolean protectedBlock(Level level, BlockPos pos) {
        if(level.dimension()!=Level.END) return false;
        var index=ACTIVE.get().get(level);
        if(index==null) return false;
        var point=Vec3.atCenterOf(pos);
        for(var field:index.at(point)) {
            var diff=point.subtract(field.center);
            if(diff.y>=-1 && diff.y<=30 && diff.horizontalDistanceSqr()<23*23) return true;
        }
        return false;
    }

    static void register() {
        PlayerBlockBreakEvents.BEFORE.register((level,p,pos,state,block)-> !protectedBlock(level,pos));
        // Fabric USE_ON delegates to the item's useOn only for null. PASS replaces it.
        ItemEvents.USE_ON.register(ctx->protectedBlock(ctx.getLevel(),ctx.getClickedPos())
                || protectedBlock(ctx.getLevel(),ctx.getClickedPos().relative(ctx.getClickedFace()))
                ? InteractionResult.FAIL : null);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((target,source,amount)->{
            var attacker=source.getEntity();
            if(attacker==null || target.level().dimension()!=Level.END) return true;
            return at(target.level(),target.position())==at(attacker.level(),attacker.position());
        });
    }

    public static boolean blocked(Player p,Level destination,Vec3 target) {
        return !p.isSpectator() && !p.isCreative() && p.isAlive()
                && at(p.level(),p.position())!=at(destination,target);
    }

    public static Vec3 constrain(Player p,Vec3 motion) {
        if(p.level().dimension()!=Level.END || p.isSpectator() || p.isCreative()) return motion;
        var index=ACTIVE.get().get(p.level());
        if(index==null) return motion;
        var pos=p.position();
        for(var field:index.at(pos)) {
            if(field.contains(pos)) return field.clip(pos,motion);
            if(field.contains(pos.add(motion))) return Vec3.ZERO;
        }
        return motion;
    }

    Vec3 clip(Vec3 pos,Vec3 motion) {
        double x=pos.x-center.x,z=pos.z-center.z;
        double dy=clamp(motion.y,center.y-pos.y,center.y+HEIGHT-pos.y);
        double a=x+motion.x,b=z+motion.z;
        if(a*a+b*b<=R*R) return dy==motion.y ? motion : new Vec3(motion.x,dy,motion.z);
        double scale=(R-.001)/sqrt(a*a+b*b);
        return new Vec3(a*scale-x,dy,b*scale-z);
    }
}
