package hu.kovtamas.echoesofthevoid;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class EchoSurface {
    static boolean anchored(Level level, WindSpire.Column c) {
        if (!c.hasCore() || c.height()<5) return false;
        var state=level.getBlockState(c.pos());
        return state.is(GardenContent.HEART) && state.getValue(GaleHeart.ANCHORED);
    }

    // Only clip the downward part of an already collision-resolved movement.
    // The sea never places water blocks and permits travel upwards from below.
    public static Vec3 land(Player player,Vec3 motion) {
        if(motion.y>=0 || player.isSpectator() || player.isPassenger() || player.getAbilities().flying) return motion;
        var level=player.level();
        double floor=Double.NEGATIVE_INFINITY, y=player.getY();
        int sea=WidowReef.SHORE-Widow.DEPTH;
        if(level.dimension()==Level.END && y>=sea && y+motion.y<=sea) {
            for(var w:level.getEntitiesOfClass(Widow.class,player.getBoundingBox().inflate(70),
                    w->w.getType()==Widow.BODY && w.inside(player))) {
                floor=w.center().y-Widow.DEPTH;
            }
        }
        if(!player.isShiftKeyDown() && !player.isFallFlying()) for(var c:WindSpire.columns(level)) {
            double h=c.pos().getY()+4;
            if(y>=h && y+motion.y<=h && Math.hypot(player.getX()-c.pos().getX()-.5,
                    player.getZ()-c.pos().getZ()-.5)<=c.radius() && anchored(level,c)) floor=Math.max(floor,h);
        }
        if(y<floor || y+motion.y>floor) return motion;
        player.resetFallDistance();
        return new Vec3(motion.x,floor-y,motion.z);
    }
}
