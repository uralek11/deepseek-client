package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class FluidRenderEvent extends CancellableEvent {
   private final FluidState fluidState;
   private final BlockState blockState;
   private final BlockPos pos;

   public FluidRenderEvent(BlockState var1, FluidState var2, BlockPos var3) {
      this.blockState = var1;
      this.fluidState = var2;
      this.pos = var3;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public BlockState getBlockState() {
      return this.blockState;
   }

   public FluidState getFluidState() {
      return this.fluidState;
   }
}
