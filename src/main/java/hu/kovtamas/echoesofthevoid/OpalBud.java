package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

final class OpalBud extends Block {
    static final int LIMIT = 14;
    private static final MapCodec<OpalBud> CODEC = simpleCodec(OpalBud::new);
    OpalBud(Properties properties) { super(properties); }
    @Override protected MapCodec<OpalBud> codec() { return CODEC; }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        var next = pos.below();
        for (int length=0; length<LIMIT; length++, next=next.below()) {
            if (next.getY()<level.getMinY()) return;
            var here=level.getBlockState(next);
            if (here.is(GardenContent.CRYSTAL)) continue;
            if (!here.isAir() || !windAt(level,next)) return;
            if (level.setBlockAndUpdate(next,Gravitite.segment(0))) {
                level.sendParticles(ParticleTypes.GLOW, next.getX()+.5,next.getY(),next.getZ()+.5,
                        5,.16,.3,.16,.012);
            }
            return;
        }
    }

    private static boolean windAt(ServerLevel level, BlockPos pos) {
        // Read wind at the growing end, never at the roof. A blocked side of a spire
        // can't feed a farm through a floor even if the central shaft is open.
        var point=Vec3.atCenterOf(pos);
        for (var c:WindSpire.columns(level)) {
            if (c.hasCore() && c.strength(point)>0 && clear(level,pos,c.pos().getY())) return true;
        }
        if (level.dimension()!=Level.END || pos.getY()<=WindField.FLOOR) return false;
        int i=WindField.cellX(point.x), j=WindField.cellZ(point.z);
        for(int x=i-1;x<=i+1;x++) for(int z=j-1;z<=j+1;z++) {
            var t=WindField.thermal(x,z,level.getGameTime());
            if (t!=null && t.strength(point.x,point.y,point.z)>.01)
                return clear(level,pos,WindField.FLOOR-1);
        }
        return false;
    }

    private static boolean clear(ServerLevel level, BlockPos p, int floor) {
        var check=p.mutable();
        for(int y=p.getY()-1;y>floor;y--) {
            check.setY(y);
            var state=level.getBlockState(check);
            if(!state.getCollisionShape(level,check).isEmpty()) return false;
        }
        return true;
    }
}
