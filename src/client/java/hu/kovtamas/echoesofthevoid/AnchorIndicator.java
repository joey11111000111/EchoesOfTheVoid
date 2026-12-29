package hu.kovtamas.echoesofthevoid;

import java.lang.ref.WeakReference;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The HUD follows the actual position used by the field, without interpolation or a timer. */
enum AnchorIndicator {
    HIDDEN, STEADY, EDGE;

    private static final int WARNING = 2;
    private static final Probe LOCAL = new Probe();

    static AnchorIndicator at(Player player) {
        var fields = EbbCore.index(player.level());
        if (fields == null || fields.all().isEmpty() || !player.isAlive() || player.isSpectator()) return HIDDEN;
        var feet = player.position();
        var state = LOCAL.sample(fields, feet);
        return state != HIDDEN && DuelField.at(player.level(), feet) != null ? HIDDEN : state;
    }

    // One sample for the local player. Neither the old level nor its index is kept alive.
    static final class Probe {
        private WeakReference<FieldIndex<AABB>> index = new WeakReference<>(null);
        private long revision;
        private Vec3 point;
        private AnchorIndicator result;

        AnchorIndicator sample(FieldIndex<AABB> fields, Vec3 feet) {
            if (index.get() != fields) index = new WeakReference<>(fields);
            else if (revision == fields.revision() && feet.equals(point)) return result;
            revision = fields.revision();
            point = feet;
            result = classify(fields, feet);
            return result;
        }
    }

    private static AnchorIndicator classify(FieldIndex<AABB> fields, Vec3 feet) {
        AABB inside = null;
        for (var box : fields.at(feet)) {
            if (!box.contains(feet)) continue;
            inside = box;
            if (feet.x - box.minX > WARNING && box.maxX - feet.x > WARNING
                    && feet.y - box.minY > WARNING && box.maxY - feet.y > WARNING
                    && feet.z - box.minZ > WARNING && box.maxZ - feet.z > WARNING) return STEADY;
        }
        if (inside == null) return HIDDEN;
        if (fields.all().size() == 1) return EDGE;
        // Most edges are uncovered. Test the first nearby face before considering a seam.
        int x = (int)Math.floor(feet.x), y = (int)Math.floor(feet.y), z = (int)Math.floor(feet.z);
        if (feet.x - inside.minX <= WARNING) x = (int)inside.minX - 1;
        else if (inside.maxX - feet.x <= WARNING) x = (int)inside.maxX;
        else if (feet.y - inside.minY <= WARNING) y = (int)inside.minY - 1;
        else if (inside.maxY - feet.y <= WARNING) y = (int)inside.maxY;
        else if (feet.z - inside.minZ <= WARNING) z = (int)inside.minZ - 1;
        else z = (int)inside.maxZ;
        for (var box : fields.atBlock(x,z)) {
            if (!box.contains(x,y,z)) continue;
            if (coversSeam(inside, box, feet)) return STEADY;
            return exposed(fields, feet, inside) ? EDGE : STEADY;
        }
        return EDGE;
    }

    // The second box covers the first block beyond a face, so there is no gap.
    // If both span the warning zone on two axes, they only need to bridge the third.
    private static boolean coversSeam(AABB a, AABB b, Vec3 p) {
        double x0=p.x-WARNING, x1=p.x+WARNING, y0=p.y-WARNING, y1=p.y+WARNING, z0=p.z-WARNING, z1=p.z+WARNING;
        boolean x=Math.max(a.minX,b.minX)<x0 && Math.min(a.maxX,b.maxX)>x1;
        boolean y=Math.max(a.minY,b.minY)<y0 && Math.min(a.maxY,b.maxY)>y1;
        boolean z=Math.max(a.minZ,b.minZ)<z0 && Math.min(a.maxZ,b.maxZ)>z1;
        return (y && z && Math.min(a.minX,b.minX)<x0 && Math.max(a.maxX,b.maxX)>x1)
                || (x && z && Math.min(a.minY,b.minY)<y0 && Math.max(a.maxY,b.maxY)>y1)
                || (x && y && Math.min(a.minZ,b.minZ)<z0 && Math.max(a.maxZ,b.maxZ)>z1);
    }

    // Only at irregular joins. All faces lie on integer coordinates, so check the
    // block columns touched by a two-block sphere, including across index cells.
    private static boolean exposed(FieldIndex<AABB> fields, Vec3 feet, AABB inside) {
        int startX = (int)Math.ceil(feet.x) - WARNING - 1;
        int startZ = (int)Math.ceil(feet.z) - WARNING - 1;
        for (int x = startX; x <= feet.x + WARNING; x++) {
            double dx = Math.max(0, Math.abs(feet.x - x - .5) - .5);
            for (int z = startZ; z <= feet.z + WARNING; z++) {
                double dz = Math.max(0, Math.abs(feet.z - z - .5) - .5);
                double remaining = WARNING * WARNING - dx * dx - dz * dz;
                if (remaining < 0) continue;
                double reach = Math.sqrt(remaining);
                int y = (int)Math.ceil(feet.y - reach) - 1;
                if (inside.contains(x,y,z) && inside.maxY > feet.y + reach) continue;
                var local = fields.atBlock(x,z);
                while (y <= feet.y + reach) {
                    int next = y;
                    for (int i=0; i<local.size(); i++) {
                        var box = local.get(i);
                        if (box.contains(x,y,z)) {
                            next = (int)box.maxY;
                            break;
                        }
                    }
                    if (next == y) return true;
                    y = next;
                }
            }
        }
        return false;
    }

    // One gentle pulse per second. The icon remains visible even at its dimmest.
    float opacity(int ticks, float partial) {
        return switch (this) {
            case HIDDEN -> 0;
            case STEADY -> 1;
            case EDGE -> (float)(.74 + .26 * Math.cos((ticks % 20 + partial) * Math.PI / 10));
        };
    }
}
