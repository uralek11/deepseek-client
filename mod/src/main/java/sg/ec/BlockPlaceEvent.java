package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BlockPlaceEvent extends Event {
   private final BlockState blockState;
   private final BlockPos pos;

   public BlockPlaceEvent(BlockPos var1, BlockState var2) {
      this.pos = var1;
      this.blockState = var2;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public BlockState getBlockState() {
      return this.blockState;
   }
}
