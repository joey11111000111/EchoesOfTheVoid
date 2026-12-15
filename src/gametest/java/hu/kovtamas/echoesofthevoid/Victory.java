package hu.kovtamas.echoesofthevoid;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class Victory {
    // Flight fixtures use a genuine first victory, never a preview-only bypass in the mod.
    public static void unlock(ClientGameTestContext c, TestServerContext server) {
        server.runCommand("gamemode creative @a");
        server.runCommand("execute in minecraft:the_end run tp @a 0 154 0");
        c.waitFor(m -> m.level!=null && m.level.dimension()==Level.END,600);
        for(int i=0;i<100 && server.computeOnServer(s -> s.getLevel(Level.END).getDragons().isEmpty());i++)
            c.waitTicks(10);
        server.runOnServer(s -> check(s.getLevel(Level.END),false));
        c.runOnClient(m -> check(m.level,false));
        server.runCommand("execute in minecraft:the_end run kill @e[type=minecraft:ender_dragon]");
        c.waitFor(m -> VoidCurrents.age(m.level.getGameTime())>=0,450);
        server.runOnServer(s -> check(s.getLevel(Level.END),true));
        c.runOnClient(m -> check(m.level,true));
        server.runCommand("gamemode spectator @a");
    }

    private static void check(Level level,boolean active) {
        var p=new Vec3(2065,126,-898);
        var w=FlightWind.nearby(level,p);
        if (w.streams().isEmpty()==active || w.thermals().isEmpty()==active ||
                FlightWind.columns(level,p).isEmpty()==active)
            throw new AssertionError("Unexpected wind state "+active+" on "+level);
    }
}
