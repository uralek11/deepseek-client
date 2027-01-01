package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BlockUpdateEvent extends Event {
   private final BlockPos pos;
   private final BlockState oldState;
   private final BlockState newState;

   public boolean isPlacement() {
      return this.oldState.isAir() && !this.newState.isAir();
   }

   public boolean isRemoval() {
      return !this.oldState.isAir() && this.newState.isAir();
   }

   public BlockState getOldState() {
      return this.oldState;
   }

   public BlockUpdateEvent(BlockPos var1, BlockState var2, BlockState var3) {
      this.pos = var1;
      this.oldState = var2;
      this.newState = var3;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public boolean isStateChanged() {
      return this.oldState != this.newState;
   }

   public BlockState getNewState() {
      return this.newState;
   }
}
