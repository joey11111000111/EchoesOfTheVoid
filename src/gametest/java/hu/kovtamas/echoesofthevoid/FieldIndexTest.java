package hu.kovtamas.echoesofthevoid;

import java.util.ArrayList;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static hu.kovtamas.echoesofthevoid.AnchorRules.*;

/** Standalone check against an exhaustive search, including negative cell boundaries. */
final class FieldIndexTest {
    public static void main(String[] args) {
        checkAnchorSizes();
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
                anchors.put(p, bounds(p, 1+random.nextInt(4), 1+random.nextInt(4)));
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
        checkBloomSound(positions,random);
        System.out.println("Anchor, spire and wind bloom index checks passed");
    }

    private static void checkAnchorSizes() {
        var pos = new BlockPos(-32, 60, 31);
        var data = new int[DATA_SIZE];
        for (int x=1; x<=4; x++) for (int y=1; y<=4; y++) {
            int button = choice(x,y);
            assert button>=1 && button<=16 && horizontal(button)==x && vertical(button)==y;
            var box = bounds(pos,x,y);
            assert box.getXsize()==8*x && box.getZsize()==8*x && box.getYsize()==8*y;
            assert box.contains(-32-4*x,60-4*y,31-4*x);
            assert !box.contains(-32+4*x,60,31) && !box.contains(-32,60+4*y,31);
            for (int a=0; a<=4; a++) for (int b=0; b<=4; b++) {
                data[PAID_HORIZONTAL]=a;
                data[PAID_VERTICAL]=b;
                assert price(x,y,data)==8*(Math.max(0,x-a)+Math.max(0,y-b));
                assert price(0,0,data)==0;
            }
        }
        assert horizontal(0)==0 && vertical(0)==0;
    }

    private static void checkBloomSound(ArrayList<BlockPos> positions, Random random) {
        var index = new FieldIndex<Vec3>(point -> 15);
        for (var p : positions) index.put(p,Vec3.atBottomCenterOf(p.above()));
        for (var p : positions) {
            var old = index.get(p);
            index.put(p,old.add(0,1,0));
            if (index.at(old).contains(old)) throw new AssertionError("Replaced bloom still indexed");
            if (random.nextBoolean()) index.remove(p);
            for (int n=0; n<50; n++) {
                var ear = old.add(random.nextDouble(-18,18),random.nextDouble(-2,20),random.nextDouble(-18,18));
                double nearest = 15*15, local = nearest;
                for (var source : index.all()) nearest = Math.min(nearest, soundDistance(source,ear));
                for (var source : index.at(ear)) local = Math.min(local, soundDistance(source,ear));
                if (local != nearest) throw new AssertionError("Incorrect sound distance at "+ear);
            }
        }
    }

    private static double soundDistance(Vec3 source,Vec3 ear) {
        return ear.distanceToSqr(source.x,Math.clamp(ear.y,source.y,source.y+17),source.z);
    }
}
