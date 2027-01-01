package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public interface BlockStateProvider {
   BlockState getBlockState(BlockPos var1);

   int getLength();

   int getHeight();

   int getWidth();
}
