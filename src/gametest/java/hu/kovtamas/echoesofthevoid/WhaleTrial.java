package hu.kovtamas.echoesofthevoid;

import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class WhaleTrial {
    public static void run(ClientGameTestContext c) {
        try(var world=c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s->{
            s.setName("Whale trial");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            var server=world.getServer();
            String tp="execute in minecraft:the_end run tp @a ";
            server.runCommand("gamemode spectator @a");
            server.runCommand("gamerule minecraft:fall_damage false");
            server.runCommand(tp+"-1667 49 6833 0 0");
            c.waitFor(m->m.level!=null && m.level.dimension()==Level.END && m.player!=null,600);
            c.runOnClient(m->m.options.hideGui=true);
            c.waitTicks(134);
            var point=new String[1];
            var area=new AABB(-1770,10,6740,-1550,78,6920);
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var list=end.getEntitiesOfClass(EchoWhale.class,area);
                if(list.size()!=1) throw new AssertionError("Expected one echo, found "+list.size());
                var w=list.getFirst();
                var home=PeakRoutes.at(w.getX(),w.getZ());
                for(int d=0;d<360;d+=3) {
                    var q=EchoWhale.orbit(home,Math.toRadians(d));
                    if(!end.noCollision(new AABB(q.x-1,q.y+6.05,q.z-1,q.x+1,q.y+8.2,q.z+1)))
                        throw new AssertionError("Blocked riding route at "+q);
                }
                double yaw=Math.toRadians(w.getYRot())+.35;
                System.out.println("Echo at "+w.position()+" heading "+w.getYRot());
                point[0]=String.format(Locale.ROOT,"%.3f %.3f %.3f %.3f 6",w.getX()+25*Math.cos(yaw),
                        w.getY()+5,w.getZ()+25*Math.sin(yaw),Math.toDegrees(yaw)+90);
            });
            server.runCommand(tp+point[0]);
            c.waitTicks(28);
            c.takeScreenshot("whale");
            server.runCommand("item replace entity @a armor.chest with minecraft:elytra");
            server.runOnServer(s->{
                var w=s.getLevel(Level.END).getEntitiesOfClass(EchoWhale.class,area).getFirst();
                point[0]=String.format(Locale.ROOT,"%.3f %.3f %.3f 0 80",w.getX(),w.getY()+11,w.getZ());
            });
            server.runCommand(tp+point[0]);
            server.runCommand("gamemode survival @a");
            c.waitFor(m->!m.player.isSpectator() && m.player.getDeltaMovement().y<-.15,50);
            c.getInput().holdKeyFor(o->o.keyJump,2);
            c.waitFor(m->m.player.isFallFlying(),12);
            c.runOnClient(m->System.out.println("Gliding onto the back at "+m.player.position()));
            c.waitTicks(70);
            c.takeScreenshot("landing");
            c.runOnClient(m->{
                System.out.println("Landing "+m.player.position()+" regeneration "+m.player.hasEffect(MobEffects.REGENERATION));
                if(!m.player.hasEffect(MobEffects.REGENERATION) || !(m.player.getVehicle() instanceof EchoWhale))
                    throw new AssertionError("Missed the back");
            });
            c.getInput().holdKeyFor(o->o.keyShift,12);
            server.runOnServer(s->System.out.println("Shift, passenger "+s.getPlayerList().getPlayers().getFirst().isPassenger()));
            c.waitFor(m->!m.player.isPassenger(),50);
            server.runCommand("gamemode spectator @a");
            server.runCommand(tp+"-1710 105 6940 0 0");
            c.waitTicks(50);
            var start=new BlockPos[1];
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                for(int x=-1750;x<-1640;x++) for(int z=6890;z<6990;z++) {
                    var p=new BlockPos.MutableBlockPos();
                    int run=0;
                    for(int y=209;y>50;y--){
                        run=end.getBlockState(p.set(x,y,z)).is(GardenContent.KELP)?run+1:0;
                        if(run>=30) {start[0]=p.immutable();return;}
                    }
                }
                throw new AssertionError("No wild vines");
            });
            var p=start[0];
            server.runCommand(tp+(p.getX()+.5)+" "+p.getY()+" "+(p.getZ()+.5)+" 0 -60");
            server.runCommand("gamemode survival @a");
            c.waitTicks(4);
            c.getInput().holdKeyFor(o->o.keyJump,100);
            c.runOnClient(m->{
                System.out.println("Climbed "+(m.player.getY()-p.getY())+" blocks at "+p);
                if(m.player.getY()<p.getY()+9)throw new AssertionError("Unable to climb");
            });
        }
    }
}
