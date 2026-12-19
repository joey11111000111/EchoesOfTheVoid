package hu.kovtamas.echoesofthevoid;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class FlightWind {
    record Nearby(int i, int j, long ticks, boolean unlocked, Object revision,
                  List<WindField.Thermal> thermals, List<WindField.Stream> streams) {}
    private static final ThreadLocal<Nearby> FLIGHT = new ThreadLocal<>();
    private static final ThreadLocal<Nearby> COLUMNS = new ThreadLocal<>();

    // Buds only sample the immediate columns. Avoid scanning all possible distant stream
    // sources on every random block tick in a crystal field.
    static List<WindField.Thermal> columns(Level level,Vec3 pos) {
        return sample(level, pos, false).thermals;
    }

    // Include distant sources: the end of a stream can be nearly five cells from its origin.
    static Nearby nearby(Level level,Vec3 pos) {
        return sample(level, pos, true);
    }

    private static Nearby sample(Level level, Vec3 pos, boolean includeStreams) {
        long ticks = level.getGameTime();
        int i = WindField.cellX(pos.x), j = WindField.cellZ(pos.z);
        boolean unlocked = DragonWind.unlocked(level);
        Object revision = WindTides.revision(level);
        var cache = includeStreams ? FLIGHT : COLUMNS;
        var cached = cache.get();
        if (cached != null && cached.ticks == ticks && cached.i == i && cached.j == j
                && cached.unlocked == unlocked && cached.revision == revision) return cached;
        int radius = includeStreams ? 2 : 1;
        var thermals = new ArrayList<WindField.Thermal>(unlocked ? (includeStreams ? 25 : 9) : 0);
        if (unlocked) {
            for (int a=i-radius; a<=i+radius; a++) for (int b=j-radius; b<=j+radius; b++) {
                var t = WindField.thermal(a, b, ticks);
                if (t != null) thermals.add(t);
            }
        }
        List<WindField.Stream> streams = List.of();
        if (unlocked && includeStreams) {
            streams = new ArrayList<>();
            for (int a=i-7; a<=i+7; a++) for (int b=j-7; b<=j+7; b++) {
                var s = WindField.stream(a, b, ticks);
                if (s != null && s.near(pos.x, pos.z, 1100)) streams.add(s);
            }
        }
        WindTides.apply(level,ticks,thermals);
        cached = new Nearby(i, j, ticks, unlocked, revision, thermals, streams);
        cache.set(cached);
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
