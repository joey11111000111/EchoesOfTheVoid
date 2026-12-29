package hu.kovtamas.echoesofthevoid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static hu.kovtamas.echoesofthevoid.GardenContent.*;

final class HangingCage {
    static BlockPos site(PeakRoutes.Range range, long worldSeed) {
        return range != null && CagePlan.selected(worldSeed ^ range.salt()) ? center(range) : null;
    }

    static boolean occupiesColumn(BlockPos site, int x, int z) {
        if (site == null) return false;
        int i = x - site.getX(), j = z - site.getZ();
        return Math.abs(i) <= CagePlan.EDGE && Math.abs(j) <= CagePlan.EDGE
                && CagePlan.INSTANCE.column(i, j) != null;
    }

    static BlockPos center(PeakRoutes.Range range) {
        var lane=range.lane();
        double u=(range.salt()&1)==0 ? -132 : 132;
        return new BlockPos((int)Math.round(range.x()+u*lane.dz()+105*lane.dx()),82,
                (int)Math.round(range.z()-u*lane.dx()+105*lane.dz()));
    }

    static boolean build(ChunkAccess c, BlockPos.MutableBlockPos pos, BlockPos origin, int x, int z, double grit) {
        int i=x-origin.getX(), j=z-origin.getZ();
        double clearance=61+grit*.22;
        if(i*i+j*j>clearance*clearance) return false;
        int top=c.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z);
        for(int y=top;y>=c.getMinY();y--) {
            pos.set(x,y,z);
            if(c.getBlockState(pos).is(Blocks.END_STONE)) c.setBlockState(pos,Blocks.AIR.defaultBlockState());
        }
        if(Math.abs(i)>CagePlan.EDGE || Math.abs(j)>CagePlan.EDGE) return true;
        var tiles=CagePlan.INSTANCE.column(i,j);
        if(tiles==null) return true;
        for(int k=0;k<tiles.length;k++) {
            if(tiles[k]==null) continue;
            pos.set(x,origin.getY()+k-1,z);
            if(c.getBlockState(pos).isAir()) c.setBlockState(pos,state(tiles[k],i,j));
        }
        return true;
    }

    private static BlockState state(CagePlan.Tile tile,int x,int z) {
        return switch(tile) {
            case NORTH,EAST,SOUTH,WEST -> EDDY.defaultBlockState().setValue(HORIZONTAL_FACING,
                    switch(tile) {
                        case NORTH -> Direction.NORTH;
                        case EAST -> Direction.EAST;
                        case WEST -> Direction.WEST;
                        default -> Direction.SOUTH;
                    });
            case STEP -> TidalStep.at(x,z);
            case BASIN -> BASIN.defaultBlockState();
            case DEEP -> DEEP.defaultBlockState();
            case SHALE -> SHALE.defaultBlockState();
            case RIB -> Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            case BRASS -> Blocks.WAXED_CUT_COPPER.defaultBlockState();
            case CHAIN -> Blocks.IRON_CHAIN.defaultBlockState();
            case PEARL -> PEARL.defaultBlockState();
            case NACRE -> NACRE.defaultBlockState();
            case BAR -> BAR.defaultBlockState();
            case JADE -> GLASS.defaultBlockState();
        };
    }
}
