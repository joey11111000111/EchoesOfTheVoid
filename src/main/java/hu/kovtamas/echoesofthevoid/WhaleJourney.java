package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** The approach ends tangentially on the circle. Its duration doesn't depend on the local wind. */
record WhaleJourney(Vec3 start, Vec3 centre, Vec3 forward, long birth) {
    static final Codec<WhaleJourney> CODEC=RecordCodecBuilder.create(i->i.group(
            Vec3.CODEC.fieldOf("start").forGetter(WhaleJourney::start),
            Vec3.CODEC.fieldOf("centre").forGetter(WhaleJourney::centre),
            Vec3.CODEC.fieldOf("forward").forGetter(WhaleJourney::forward),
            Codec.LONG.fieldOf("birth").forGetter(WhaleJourney::birth)).apply(i,WhaleJourney::new));
    static final int ARRIVE=350;
    static final double ORBIT=9.5;

    Vec3 at(int tick) {
        Vec3 inward=centre.subtract(start).normalize();
        Vec3 side=new Vec3(-inward.z,0,inward.x);
        if(tick>=ARRIVE) {
            double a=(tick-ARRIVE)*.015;
            return centre.add(side.scale(ORBIT*cos(a))).add(inward.scale(ORBIT*sin(a)))
                    .add(0,1.35*sin(a*.6),0);
        }
        double t=(double)tick/ARRIVE,u=1-t;
        Vec3 end=centre.add(side.scale(ORBIT));
        return start.scale(u*u*u).add(start.add(forward.scale(12)).scale(3*u*u*t))
                .add(end.subtract(inward.scale(16)).scale(3*u*t*t)).add(end.scale(t*t*t))
                .add(0,2.4*sin(PI*t),0);
    }

    static WhaleJourney choose(ServerLevel end, EchoWhale whale){
        var start=whale.position();
        double bearing=toRadians(whale.getYRot()+90);
        var forward=new Vec3(cos(bearing),0,sin(bearing));
        long now=end.getGameTime();
        WhaleJourney best=null;
        double score=-Double.MAX_VALUE;
        int base=WindField.FLOOR;
        // Keep the new centre in the forward cone. Open void and separation break ties,
        // but neither can send a rider back past the tail.
        var nearby=FlightWind.nearby(end,start).thermals();
        for(int k=0;k<=8;k++){
            double angle=bearing+(k%2==0?1:-1)*ceil(k/2.0)*PI/12;
            double radius=54+6*cos(k*2);
            var centre=start.add(radius*cos(angle),0,radius*sin(angle));
            var trial=new WhaleJourney(start,centre,forward,now);
            // Prefer a new column in open water, also when a natural thermal is about to expire.
            double merit=cos(angle-bearing)*16;
            for(var t:nearby){
                double clearance=hypot(centre.x-t.xAt(start.y),centre.z-t.zAt(start.y))-t.radius();
                merit+=clamp(clearance-24,-70,0)*.13;
            }
            var sample=new WindField.Thermal(centre.x,centre.z,0,0,WindTides.RADIUS,1,WindField.Life.FIXED,0);
            int floor=WindTides.floorFor(end,sample);
            if(floor<0)continue;
            if(floor==0)merit+=.75;
            if(merit<=score || !trial.open(end)) continue;
            best=trial;
            base=floor;
            score=merit;
        }
        if(best!=null) WindTides.of(end).create(best.centre.x,best.centre.z,now,base);
        return best;
    }

    private boolean open(ServerLevel end){
        // No forced chunk loads. Leave a full exit for the glide above the circle.
        for(int i=0;i<ARRIVE+425;i+=10){
            Vec3 p=at(i);
            if(!end.isLoaded(BlockPos.containing(p)) || !EchoWhale.clear(end,p)
                    || !end.noCollision(new AABB(p.x-2,p.y,p.z-2,p.x+2,p.y+9,p.z+2)))return false;
        }
        return end.noCollision(new AABB(centre.x-12,centre.y,centre.z-12,
                centre.x+12,WindField.CEILING,centre.z+12));
    }
}
