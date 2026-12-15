package hu.kovtamas.echoesofthevoid;

import java.util.Locale;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class WhaleTrial {
    public static void run(ClientGameTestContext c) {
        TestWorldSave save;
        try(var world=c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s->{
            s.setName("Whale trial");
            s.setSeed("2612");
            s.setAllowCommands(true);
        }).create()) {
            save=world.getWorldSave();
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
            server.runCommand("item replace entity @a armor.head with echoes_of_the_void:echo_lens");
            c.runOnClient(m->{
                m.options.hideGui=false;
                m.gui.getChat().clearMessages(false);
                m.player.setXRot(-5);
            });
            c.waitTicks(50);
            c.takeScreenshot("ready");
            c.runOnClient(m -> m.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(m.player)));
            c.waitTicks(4);
            var mouse=c.computeOnClient(m -> {
                var bounds=(hu.kovtamas.echoesofthevoid.client.mixin.InventoryBounds)m.screen;
                int scale=m.getWindow().getGuiScale();
                return new int[]{(bounds.echoesLeft()+bounds.echoesWidth()+18)*scale,(bounds.echoesTop()+49)*scale};
            });
            c.getInput().setCursorPos(mouse[0],mouse[1]);
            c.waitTicks(5);
            c.runOnClient(m -> System.out.println("Hint hover "+m.mouseHandler.getScaledXPos(m.getWindow())+" "+m.mouseHandler.getScaledYPos(m.getWindow())));
            c.takeScreenshot("lift_hint");
            c.runOnClient(m -> m.screen.onClose());
            c.waitTicks(5);
            c.getInput().holdKeyFor(o->o.keyJump,10);
            c.waitTicks(6);
            c.runOnClient(m->{
                if(((EchoWhale)m.player.getVehicle()).callState()!=0) throw new AssertionError("Early release");
            });
            c.getInput().holdKey(o->o.keyJump);
            c.waitFor(m->((EchoWhale)m.player.getVehicle()).callState()>=10,20);
            c.takeScreenshot("charging");
            c.waitFor(m->((EchoWhale)m.player.getVehicle()).callState()==EchoWhale.CHARGE,25);
            c.takeScreenshot("answered");
            server.runOnServer(s->{
                var rider=s.getPlayerList().getPlayers().getFirst();
                var whale=(EchoWhale)rider.getVehicle();
                var tide=WindTides.active(whale.level()).stream().filter(WindTides.Tide::gift).findFirst().orElseThrow();
                var offset=new net.minecraft.world.phys.Vec3(tide.x()-whale.getX(),0,tide.z()-whale.getZ());
                double alignment=whale.getLookAngle().dot(offset.normalize());
                long remaining=rider.getAttachedOrElse(EchoWhale.NEXT_CALL,0L)-whale.level().getGameTime();
                System.out.println("Call alignment "+alignment+" rest "+remaining);
                if(alignment<.48 || remaining<3570 || remaining>3600)throw new AssertionError("Call direction or rest");
            });
            c.waitTicks(30);
            c.getInput().releaseKey(o->o.keyJump);
            c.waitFor(m->((EchoWhale)m.player.getVehicle()).callState()==EchoWhale.USED,10);
            c.waitTicks(16);
            c.runOnClient(m -> {
                if(((EchoWhale)m.player.getVehicle()).restSeconds()<170)throw new AssertionError("Missing timer");
            });
            c.takeScreenshot("spent");
            var gift=new WindTides.Tide[1];
            c.runOnClient(m->{
                var winds=WindTides.active(m.level).stream().filter(WindTides.Tide::gift).toList();
                if(winds.size()!=1)throw new AssertionError("Expected one personal current, got "+winds);
                var t=gift[0]=winds.getFirst();
                var field=FlightWind.nearby(m.level,m.player.position());
                if (field.thermals().size()!=1 || !field.streams().isEmpty() ||
                        field.thermals().getFirst().x()!=t.x()) throw new AssertionError("Only whale lift before victory");
                double d=Math.hypot(m.player.getX()-t.x(),m.player.getZ()-t.z());
                System.out.println("Gift "+t+" distance "+d);
                if(d<40 || d>68 || t.wind(m.level.getGameTime()).life().end()>=1)
                    throw new AssertionError("Missing animated approach");
                m.player.setYRot((float)Math.toDegrees(Math.atan2(m.player.getX()-t.x(),t.z()-m.player.getZ())));
                m.player.setXRot(-15);
            });
            c.waitTicks(95);
            c.takeScreenshot("birth");
            c.waitTicks(215);
            for(int i=0;i<3;i++){
                c.runOnClient(m->{
                    var t=gift[0];
                    var p=m.player;
                    double d=Math.hypot(p.getX()-t.x(),p.getZ()-t.z());
                    System.out.println("Circling "+(m.level.getGameTime()-t.birth())+" radius "+d);
                    if(!(p.getVehicle() instanceof EchoWhale) || Math.abs(d-9.5)>.5 ||
                            t.wind(m.level.getGameTime()).strength(p.getX(),p.getY(),p.getZ())<.35)
                        throw new AssertionError("Missed the circle");
                });
                c.waitTicks(40);
            }
            c.takeScreenshot("ride");
            c.runOnClient(m->{
                var giftWind=gift[0];
                var held=new WindTides.Tide(giftWind.x(),giftWind.z(),0,5000,0,true);
                if(held.wind(3250).life().power()!=1 || held.wind(4999).life().power()>.001)
                    throw new AssertionError("Gift lifetime");
            });
            c.getInput().holdKeyFor(o->o.keyShift,12);
            server.runOnServer(s->System.out.println("Shift, passenger "+s.getPlayerList().getPlayers().getFirst().isPassenger()));
            c.waitFor(m->!m.player.isPassenger(),50);
            c.runOnClient(m->{
                var p=m.player;
                p.setXRot(-5);
                p.setYRot((float)Math.toDegrees(Math.atan2(p.getX()-gift[0].x(),gift[0].z()-p.getZ())));
            });
            c.waitFor(m->m.player.getDeltaMovement().y<-.12,85);
            c.getInput().holdKeyFor(o->o.keyJump,2);
            c.waitFor(m->m.player.isFallFlying(),25);
            c.waitFor(m->m.player.getDeltaMovement().y>.12,75);
            c.runOnClient(m->System.out.println("Gift lift "+m.player.getDeltaMovement()));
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
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                var w=end.getEntitiesOfClass(EchoWhale.class,area.inflate(70)).getFirst();
                double away=Math.hypot(w.getX()-gift[0].x(),w.getZ()-gift[0].z());
                System.out.println("Departed, distance to current "+away);
                if(away<20)throw new AssertionError("Still circling");
                var player=s.getPlayerList().getPlayers().getFirst();
                player.snapTo(w.getX(),w.getY()+6.1,w.getZ());
                if(!player.startRiding(w))throw new AssertionError("Remount");
            });
            c.waitFor(m->m.player.getVehicle() instanceof EchoWhale w && w.callState()<0,100);
            c.getInput().holdKeyFor(o->o.keyJump,35);
            c.takeScreenshot("rest");
            server.runOnServer(s->{
                var end=s.getLevel(Level.END);
                if(WindTides.active(end).stream().filter(WindTides.Tide::gift).count()!=1)
                    throw new AssertionError("Second call during rest");
                s.getPlayerList().getPlayers().getFirst().stopRiding();
            });
        }
        try(var restored=save.open()){
            restored.getServer().runOnServer(s->{
                if(WindTides.active(s.getLevel(Level.END)).stream().noneMatch(WindTides.Tide::gift))
                    throw new AssertionError("Lost gift in save");
                var p=s.getPlayerList().getPlayers().getFirst();
                if(p.getAttachedOrElse(EchoWhale.NEXT_CALL,0L)<=p.level().getGameTime())
                    throw new AssertionError("Lost rest time in save");
                System.out.println("Restored current and player rest time");
            });
        }
    }
}
