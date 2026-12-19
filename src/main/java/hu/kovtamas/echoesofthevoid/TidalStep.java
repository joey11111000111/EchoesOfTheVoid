package hu.kovtamas.echoesofthevoid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One quarter of the inlay is repeated around the four sides of the basin. */
final class TidalStep extends Block {
    private static final MapCodec<TidalStep> CODEC=simpleCodec(TidalStep::new);
    private static final IntegerProperty TILE=IntegerProperty.create("tile",0,19);
    private static final VoxelShape INNER=box(0,0,0,16,8,16), OUTER=box(0,0,0,16,4,16);

    TidalStep(Properties p) { super(p); }
    @Override protected MapCodec<TidalStep> codec(){ return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(TILE);
    }

    @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext ctx) {
        return state.getValue(TILE)%5<2 ? INNER : OUTER;
    }

    // Work in the north quadrant, rotating the coordinates back for each quarter turn.
    static int tile(int x,int z) {
        for(int turn=0;turn<4;turn++) {
            if(z==-1 && (x==0 || x==1)) return 5*turn+x;
            if(z==-2 && Math.abs(x)<=1) return 5*turn+3+x;
            int next=z;
            z=-x;
            x=next;
        }
        return -1;
    }

    static BlockState at(int x,int z) {
        int tile=tile(x,z);
        return tile<0 ? null : GardenContent.TIDAL_STEP.defaultBlockState().setValue(TILE,tile);
    }
}
