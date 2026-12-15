package hu.kovtamas.echoesofthevoid;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class FlightWind {
    record Nearby(int i, int j, long ticks, List<WindField.Thermal> thermals, List<WindField.Stream> streams) {}
    private static final ThreadLocal<Nearby> CACHE = new ThreadLocal<>();

    // Buds only sample the immediate columns. Avoid scanning all possible distant stream
    // sources on every random block tick in a crystal field.
    static List<WindField.Thermal> columns(Level level,Vec3 pos) {
        int i=WindField.cellX(pos.x),j=WindField.cellZ(pos.z);
        var result=new ArrayList<WindField.Thermal>();
        if (DragonWind.unlocked(level)) for(int x=i-1;x<=i+1;x++)for(int z=j-1;z<=j+1;z++) {
            var t=WindField.thermal(x,z,level.getGameTime());
            if(t!=null)result.add(t);
        }
        WindTides.apply(level,level.getGameTime(),result);
        return result;
    }

    // Include distant sources: the end of a stream can be nearly five cells from its origin.
    static Nearby nearby(Level level,Vec3 pos) {
        long ticks=level.getGameTime();
        int i = WindField.cellX(pos.x), j = WindField.cellZ(pos.z);
        // Keep the terrain/route calculation deterministic. Only sample active winds here.
        if (!DragonWind.unlocked(level)) {
            CACHE.remove();
            var gifts = new ArrayList<WindField.Thermal>();
            WindTides.apply(level,ticks,gifts);
            return new Nearby(i,j,ticks,gifts,List.of());
        }
        var cached = CACHE.get();
        if (cached != null && cached.ticks == ticks && cached.i == i && cached.j == j) return cached;
        var thermals = new ArrayList<WindField.Thermal>();
        var streams = new ArrayList<WindField.Stream>();
        for (int a = i-7; a <= i+7; a++) for (int b = j-7; b <= j+7; b++) {
            if (Math.abs(a-i) <= 2 && Math.abs(b-j) <= 2) {
                var t = WindField.thermal(a, b, ticks);
                if (t != null) thermals.add(t);
            }
            var s = WindField.stream(a, b, ticks);
            if (s != null && s.near(pos.x, pos.z, 1100)) streams.add(s);
        }
        WindTides.apply(level,ticks,thermals);
        cached = new Nearby(i, j, ticks, thermals, streams);
        CACHE.set(cached);
        return cached;
    }

    public static boolean supports(ServerPlayer player) {
        if (player.isShiftKeyDown() || player.isPassenger() || player.isInLiquid() || player.getAbilities().flying) return false;
        if (WindSpire.lift(player) > 0 || WindBloom.Current.supports(player)) return true;
        if (player.level().dimension() != Level.END) return false;
        var p = player.position();
        var v = player.getKnownMovement();
        if (EternalCurrent.sample(p.x, p.y, p.z, v.x, v.z, DragonWind.age(player.level())).force() > 0) return true;
        var winds = nearby(player.level(),p);
        for (var t : winds.thermals) if (t.strength(p.x, p.y, p.z) > 0) return true;
        for (var s : winds.streams) if (s.strength(p.x, p.y, p.z, v.x, v.z) > 0) return true;
        return false;
    }

    private FlightWind() {}
}
