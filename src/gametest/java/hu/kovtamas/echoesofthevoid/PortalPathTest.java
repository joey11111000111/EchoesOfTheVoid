package hu.kovtamas.echoesofthevoid;

import static hu.kovtamas.echoesofthevoid.PortalPath.*;
import net.minecraft.core.BlockPos;

public final class PortalPathTest {
    private static final BlockPos START = new BlockPos(-8, -20, 1);
    private static final BlockPos PORTAL = new BlockPos(10, -21, 1);

    private static PortalPath solve(Terrain terrain) {
        var path = new PortalPath(START, PORTAL, terrain);
        path.advance(1);
        assert path.result() == null;
        for (int i = 0; i < 70 && path.result() == null; i++) path.advance(192);
        assert path.result() != null;
        return path;
    }

    private static byte hall(int x, int y, int z, boolean blocked, boolean bypass) {
        if (y < -20 || y > -19 || x < -8 || x > 10) return SOLID;
        if (bypass && ((z == 4 && Math.abs(x) <= 3) || (Math.abs(x) == 3 && z >= 1 && z <= 4)))
            return CLEAR;
        if (z != 1 || blocked && x == 0) return SOLID;
        return x == 4 ? DOOR : CLEAR;
    }

    public static void main(String[] args) {
        var straight = solve((x,y,z) -> hall(x,y,z,false,true));
        assert straight.result().size() == 17;
        assert straight.sampled(new BlockPos(0,-19,1));
        assert !straight.sampled(new BlockPos(500,-19,1));
        var detour = solve((x,y,z) -> hall(x,y,z,true,true));
        assert detour.result().size() == 23;
        assert detour.result().stream().noneMatch(Step::dashed);
        var broken = solve((x,y,z) -> hall(x,y,z,true,false));
        assert broken.result().stream().filter(Step::dashed).count() == 1;
        var stairs = solve((x,y,z) -> {
            int floor = -21 + Math.max(0, 3 - Math.abs(x));
            return z == 1 && y > floor && y <= floor + 3 ? CLEAR : SOLID;
        });
        assert stairs.result().size() == 17 && stairs.result().stream().noneMatch(Step::dashed);
        var drop = solve((x,y,z) -> {
            int floor = x < -5 ? -21 : x < -4 ? -20 : x < 0 ? -19 : -21;
            return z == 1 && y > floor && y <= floor + 4 ? CLEAR : SOLID;
        });
        assert drop.result().size() == 17 && drop.result().stream().noneMatch(Step::dashed);
        assert solve((x,y,z) -> UNKNOWN).result().isEmpty();
        assert solve((x,y,z) -> x == 0 ? BARRIER : hall(x,y,z,false,false)).result().isEmpty();
        assert solve((x,y,z) -> x == 0 ? BARRIER : y == -21 ? SOLID : CLEAR).result().isEmpty();
    }
}
