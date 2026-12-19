package hu.kovtamas.echoesofthevoid;

import java.util.ArrayList;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Standalone check against an exhaustive search, including negative cell boundaries. */
final class FieldIndexTest {
    public static void main(String[] args) {
        var anchors = new FieldIndex<AABB>(box -> (int)box.getXsize()/2);
        var spires = new FieldIndex<WindSpire.Column>(c -> (int)Math.ceil(c.radius()));
        var positions = new ArrayList<BlockPos>();
        for (int x : new int[]{-65,-32,-1,0,15,32,63}) for (int z : new int[]{-64,-31,0,31,64}) {
            positions.add(new BlockPos(x, 60, z));
        }
        var random = new Random(2612);
        for (int step=0; step<4; step++) {
            for (var p : positions) {
                if (step==3 || (step==2 && random.nextBoolean())) {
                    spires.remove(p);
                    anchors.remove(p);
                    continue;
                }
                int r = 4*(1+random.nextInt(4));
                anchors.put(p, new AABB(p.getX()-r,60-r,p.getZ()-r,p.getX()+r,60+r,p.getZ()+r));
                double radius = new int[]{12,20,28,55}[random.nextInt(4)];
                spires.put(p, new WindSpire.Column(p, 3, 200, radius, .7, 0));
            }
            for (int n=0; n<3000; n++) {
                double x = n%3==0 ? 32*(n%7-3)-.01 : random.nextDouble(-130,130);
                var point = new Vec3(x,random.nextDouble(48,85),random.nextDouble(-130,130));
                var local = anchors.at(point);
                for (var box : anchors.all()) {
                    if (box.contains(point) && !local.contains(box)) throw new AssertionError("Missing anchor");
                }
                for (var box : local) if (!anchors.all().contains(box)) throw new AssertionError("Stale anchor");
                var nearby = spires.at(point);
                for (var column : spires.all()) {
                    if (column.strength(point)>0 && !nearby.contains(column)) throw new AssertionError("Missing spire");
                }
                for (var column : nearby) if (spires.get(column.pos())!=column) throw new AssertionError("Stale spire");
            }
        }
        System.out.println("Anchor and spire index checks passed");
    }
}
