package hu.kovtamas.echoesofthevoid.test;

import hu.kovtamas.echoesofthevoid.VoidCurrents;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.impl.client.gametest.world.TestWorldSaveImpl;
import net.minecraft.world.level.Level;

/** Optional local compatibility run. Never open the original, including the preview templates. */
final class MigrationTrial {
    static void run(ClientGameTestContext c) {
        var root=Path.of(System.getProperty("echoes.migration"));
        for(String path : new String[]{"gardens/saves/WhisperingGardens","currents/saves/VoidCurrents",
                "spires/saves/WindSpire","eternal/saves/EternalCurrent","peaks/saves/InvertedPeaks",
                "shore/saves/InvertedPeaksII","range/saves/InvertedPeaksIII","yard/saves/InvertedPeaksIV",
                "dragon/template","widow/template-bow"}) {
            var source=root.resolve("run-"+path);
            if(!Files.isRegularFile(source.resolve("level.dat")))continue;
            var dest=Path.of("saves","Migration-"+path.split("/")[0]).toAbsolutePath();
            DragonTrial.snapshot(source,dest);
            try(var copy=new TestWorldSaveImpl(c,dest).open()) {
                c.waitFor(m->m.level!=null && m.player!=null && m.level.hasChunkAt(m.player.blockPosition()),500);
                c.waitTicks(45);
                boolean unlocked=copy.getServer().computeOnServer(s->s.getLevel(Level.END)
                        .getDragonFight().hasPreviouslyKilledDragon());
                c.runOnClient(m->{
                    if(m.level.dimension()==Level.END && (VoidCurrents.age(m.level.getGameTime())>=0)!=unlocked)
                        throw new AssertionError(path+" victory state");
                    System.out.println("Migration passed "+path+" victory="+unlocked);
                });
            }
        }
    }
}
