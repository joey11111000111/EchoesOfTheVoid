package hu.kovtamas.echoesofthevoid;

import java.util.ArrayList;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import static hu.kovtamas.echoesofthevoid.AnchorRules.*;

/** Standalone check against an exhaustive search, including negative cell boundaries. */
final class FieldIndexTest {
    private static void shape(SpireShape.Blocks blocks, int count, int depth, int tier, int target) {
        var result = SpireShape.measure(blocks);
        if (result.count() != count || result.depth() != depth || result.tier() != tier || result.target() != target)
            throw new AssertionError("Unexpected Nacre structure " + result);
    }

    private static void checkShapes() {
        shape((x,y,z) -> x == 0 && z == 0 && y > 0, 24, 24, 1, 57);
        shape((x,y,z) -> x == 0 && z == 0 && y > 0 && y != 12, 11, 11, 0, 12);
        shape((x,y,z) -> x == 1 && y >= 1, 0, 0, 0, 12);
        shape((x,y,z) -> x > 0 && z == 0 && y == 0, 8, 0, 0, 12);
        shape((x,y,z) -> y == 1 && x*x + z*z <= 18, 61, 1, 2, 134);
        shape((x,y,z) -> x != 0 || z != 0 || y != 0, 7224, 24, 3, 134);
        for (int layers = 1; layers <= 3; layers++) {
            int n = layers;
            shape((x,y,z) -> {
                int r = Math.max(Math.abs(x), Math.abs(z));
                return y < n && r <= 2+y && (y > 0 || r == 2) && Math.abs(x)+Math.abs(z) < 4+2*y;
            }, new int[]{0,12,57,134}[n], n-1, n, n == 1 ? 57 : 134);
        }
        shape((x,y,z) -> false, 0, 0, 0, 12);
        var column = new WindSpire.Column(new BlockPos(0,100,0), 1, 40, 12, 1, 0, 24);
        if (column.baseY() != 76 || column.topY() != 141 || column.strength(new Vec3(.5,76,.5)) != 1
                || column.strength(new Vec3(.5,75,.5)) != 0) throw new AssertionError("Custom base");
    }

    public static void main(String[] args) {
        checkShapes();
        checkAnchorSizes();
        checkDrops();
        checkAnchorIndicator();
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
                spires.put(p, new WindSpire.Column(p, 3, 200, radius, .7, 0, 2));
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

    private static void checkDrops() {
        var fields = new FieldIndex<AABB>(box -> (int)box.getXsize()/2);
        var a = new BlockPos(-32, 80, 0);
        var b = a.east(4);
        var drop = new Vec3(-30.5, 80.5, .5);
        assert !covers(null, drop);
        fields.put(a, bounds(a, 2, 1));
        fields.put(b, bounds(b, 1, 1));
        assert covers(fields, drop) && !covers(fields, drop.add(0, 4, 0));
        fields.remove(a);
        assert covers(fields, drop);
        fields.remove(b);
        assert !covers(fields, drop);
        var v = new Vec3(.1, .2, -.1).scale(.32);
        var point = drop;
        for (int i=0; i<12; i++) {
            v = settle(v);
            point = point.add(v);
        }
        assert v == Vec3.ZERO && point.y > drop.y && point.distanceTo(drop) < .2;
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

    private static void checkAnchorIndicator() {
        var index = new FieldIndex<AABB>(box -> (int)box.getXsize()/2);
        var probe = new AnchorIndicator.Probe();
        var center = new BlockPos(-36,60,28);
        var point = Vec3.atLowerCornerOf(center);
        assert probe.sample(index,point)==AnchorIndicator.HIDDEN;
        for (int w=1; w<=4; w++) for (int h=1; h<=4; h++) {
            index.put(center,bounds(center,w,h));
            for (var dir : net.minecraft.core.Direction.values()) {
                var axis = Vec3.atLowerCornerOf(dir.getUnitVec3i());
                int radius = axis.y==0 ? 4*w : 4*h;
                assert probe.sample(index,point.add(axis.scale(radius-2.001)))==AnchorIndicator.STEADY;
                assert probe.sample(index,point.add(axis.scale(radius-2)))==AnchorIndicator.EDGE;
                assert probe.sample(index,point.add(axis.scale(radius-.001)))==AnchorIndicator.EDGE;
                assert probe.sample(index,point.add(axis.scale(radius+.001)))==AnchorIndicator.HIDDEN;
            }
        }
        // A seam across a negative cell boundary, a step, a one-block gap and a resize at rest.
        index.put(center,bounds(center,1,1));
        var seam = point.add(3.5,0,0);
        assert probe.sample(index,seam)==AnchorIndicator.EDGE;
        var next = center.east(8);
        index.put(next,bounds(next,1,1));
        assert probe.sample(index,seam)==AnchorIndicator.STEADY;
        assert probe.sample(index,seam.add(.5,0,0))==AnchorIndicator.STEADY;
        assert probe.sample(index,seam.add(0,0,2))==AnchorIndicator.EDGE;
        index.remove(next);
        index.put(next.east(),bounds(next.east(),1,1));
        assert probe.sample(index,seam)==AnchorIndicator.EDGE;
        index.remove(next.east());
        index.put(next.north(3),bounds(next.north(3),1,1));
        assert probe.sample(index,seam)==AnchorIndicator.EDGE;
        assert probe.sample(index,point.add(2.1,0,0))==AnchorIndicator.STEADY;
        index.put(next.south(3),bounds(next.south(3),1,1));
        assert probe.sample(index,seam)==AnchorIndicator.STEADY;
        index.remove(next.south(3));
        index.put(center,bounds(center,2,1));
        assert probe.sample(index,seam)==AnchorIndicator.STEADY;
        index.remove(center);
        assert probe.sample(index,seam)==AnchorIndicator.HIDDEN;
        var other = new FieldIndex<AABB>(box -> (int)box.getXsize()/2);
        other.put(center,bounds(center,1,1));
        assert probe.sample(other,seam)==AnchorIndicator.EDGE;
        for (var dir : net.minecraft.core.Direction.values()) {
            var neighbor = center.relative(dir,8);
            var axis = Vec3.atLowerCornerOf(dir.getUnitVec3i());
            var near = point.add(axis.scale(3.75));
            other.put(neighbor,bounds(neighbor,1,1));
            assert probe.sample(other,near)==AnchorIndicator.STEADY;
            other.remove(neighbor);
            assert probe.sample(other,near)==AnchorIndicator.EDGE;
        }
        assert AnchorIndicator.HIDDEN.opacity(0,0)==0 && AnchorIndicator.STEADY.opacity(10,0)==1;
        assert AnchorIndicator.EDGE.opacity(0,0)==1 && AnchorIndicator.EDGE.opacity(10,0)==.48f;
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
