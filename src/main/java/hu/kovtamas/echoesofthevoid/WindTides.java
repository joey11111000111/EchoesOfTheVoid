package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import static hu.kovtamas.echoesofthevoid.WindField.*;
import static java.lang.Math.*;

/** The server takes a single terrain snapshot per observed thermal, without generating terrain. */
final class WindTides extends SavedData {
    static final int PERIOD=3000;
    static final int RADIUS=24;
    record Tide(double x,double z,long birth,long end,int floor,boolean gift) {
        static final Codec<Tide> CODEC=RecordCodecBuilder.create(i->i.group(
                Codec.DOUBLE.fieldOf("x").forGetter(Tide::x),Codec.DOUBLE.fieldOf("z").forGetter(Tide::z),
                Codec.LONG.fieldOf("birth").forGetter(Tide::birth),Codec.LONG.fieldOf("end").forGetter(Tide::end),
                Codec.INT.fieldOf("floor").forGetter(Tide::floor),Codec.BOOL.fieldOf("gift").forGetter(Tide::gift)
        ).apply(i,Tide::new));
        Thermal wind(long now) {
            // Circling prolongs only the middle of the life cycle. Keep the wave phase continuous.
            int held=(int)clamp(now-birth-PERIOD/2,0L,max(0L,end-birth-PERIOD));
            return new Thermal(x,z,0,0,RADIUS,1.42,new Life((int)(now-birth-held),PERIOD,held),floor);
        }
    }
    record Snapshot(List<Tide> entries) implements CustomPacketPayload {
        static final Type<Snapshot> TYPE=new Type<>(GardenContent.id("tides"));
        @Override public Type<Snapshot> type(){return TYPE;}
    }
    private static final SavedDataType<WindTides> DATA=new SavedDataType<>(GardenContent.id("tides"),
            WindTides::new,Tide.CODEC.listOf().fieldOf("tides").codec().xmap(WindTides::new,s->s.entries),null);
    private final List<Tide> entries=new ArrayList<>();
    private Object revision=new Object();
    private WindTides(){}
    private WindTides(List<Tide> saved){entries.addAll(saved);}
    private static volatile List<Tide> client=List.of();
    static void receive(List<Tide> winds){client=winds;}
    static WindTides of(ServerLevel end){return end.getDataStorage().computeIfAbsent(DATA);}
    static List<Tide> active(Level level) {
        return level instanceof ServerLevel end ? of(end).entries : client;
    }

    // A whale can create a wind between two samples of the same tick. Invalidate
    // both flight and growth samples without retaining a level in a thread-local.
    static Object revision(Level level) {
        return level instanceof ServerLevel end ? of(end).revision : client;
    }

    private void changed() {
        revision=new Object();
        setDirty();
    }
    static void apply(Level level,long now,List<Thermal> winds) {
        for(var e:active(level)) {
            if(now<e.birth || now>=e.end) continue;
            if(e.gift) winds.add(e.wind(now));
            else if(e.floor==0) for(int i=0;i<winds.size();i++) {
                var t=winds.get(i);
                if(e.x==t.x() && e.z==t.z()) winds.set(i,t.fromVoid());
            }
        }
    }

    // Projection of the entire tilted column onto the ground. A heightmap includes even a
    // single block floating above the void. Delay the decision if any needed chunk is missing.
    static int floorFor(ServerLevel end,Thermal t) {
        double x0=t.xAt(0),z0=t.zAt(0),dx=t.xAt(CEILING)-x0,dz=t.zAt(CEILING)-z0;
        double r=t.radius()+.71, length=dx*dx+dz*dz;
        int left=(int)floor(min(x0,x0+dx)-r),right=(int)ceil(max(x0,x0+dx)+r);
        int near=(int)floor(min(z0,z0+dz)-r),far=(int)ceil(max(z0,z0+dz)+r);
        for(int i=left>>4;i<=right>>4;i++) for(int j=near>>4;j<=far>>4;j++) {
            // From the chunk centre every block centre is less than 11 blocks away.
            double cx=i*16+8-x0,cz=j*16+8-z0;
            double t0=length==0?0:clamp((cx*dx+cz*dz)/length,0,1);
            cx-=dx*t0;
            cz-=dz*t0;
            if(cx*cx+cz*cz>(r+11)*(r+11)) continue;
            var c=end.getChunkSource().getChunkNow(i,j);
            if(c!=null && c.getHighestFilledSectionIndex()<0) continue;
            for(int x=max(i*16,left);x<=min(i*16+15,right);x++)for(int z=max(j*16,near);z<=min(j*16+15,far);z++) {
                double a=x+.5-x0,b=z+.5-z0;
                double u=length==0?0:clamp((a*dx+b*dz)/length,0,1);
                double h=a-dx*u,k=b-dz*u;
                if(h*h+k*k>r*r)continue;
                if(c==null)return -1;
                if(c.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)>=end.getMinY())return FLOOR;
            }
        }
        return 0;
    }

    private void observe(ServerLevel end,ServerPlayer p,long now){
        int i=cellX(p.getX()),j=cellZ(p.getZ());
        for(int a=i-1;a<=i+1;a++) for(int b=j-1;b<=j+1;b++){
            var t=thermal(a,b,now);
            if(t==null || hypot(t.x()-p.getX(),t.z()-p.getZ())>300)continue;
            if(entries.stream().anyMatch(e->e.x==t.x() && e.z==t.z() && !e.gift))continue;
            int base=floorFor(end,t);
            if(base<0)continue;
            long birth=now-t.life().elapsed();
            entries.add(new Tide(t.x(),t.z(),birth,birth+t.life().period(),base,false));
            changed();
        }
    }

    void create(double x,double z,long now,int floor){
        entries.add(new Tide(x,z,now,now+PERIOD,floor,true));
        changed();
    }
    void sustain(double x,double z,long birth,long now){
        for(int i=0;i<entries.size();i++){
            Tide e=entries.get(i);
            if(e.gift && e.birth==birth && e.x==x && e.z==z && e.end<now+PERIOD/2+40){
                entries.set(i,new Tide(x,z,birth,now+PERIOD/2+80,e.floor,true));
                changed();
            }
        }
    }

    static void register(){
        PayloadTypeRegistry.clientboundPlay().register(Snapshot.TYPE,StreamCodec.composite(
                ByteBufCodecs.fromCodec(Tide.CODEC).apply(ByteBufCodecs.list()),Snapshot::entries,Snapshot::new));
        var last=new WeakHashMap<ServerPlayer,Snapshot>();
        ServerTickEvents.END_LEVEL_TICK.register(end->{
            long now=end.getGameTime();
            if(end.dimension()!=Level.END || now%10!=0)return;
            var state=of(end);
            if(state.entries.removeIf(e->now>=e.end))state.changed();
            if(DragonWind.unlocked(end)) for(var p:end.players())state.observe(end,p,now);
            for(var p:end.players()){
                var snap=new Snapshot(state.entries.stream().filter(e->(e.gift || e.floor==0)
                        && hypot(e.x-p.getX(),e.z-p.getZ())<700).toList());
                if(!snap.equals(last.get(p)) && ServerPlayNetworking.canSend(p,Snapshot.TYPE)){
                    ServerPlayNetworking.send(p,snap);
                    last.put(p,snap);
                }
            }
        });
    }
}
