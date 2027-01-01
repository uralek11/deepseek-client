package sg.ec;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

public class StuckInBlockEvent extends CancellableEvent {
   private final BlockState blockState;
   private final Entity entity;

   public BlockState getBlockState() {
      return this.blockState;
   }

   public StuckInBlockEvent(Entity var1, BlockState var2) {
      this.entity = var1;
      this.blockState = var2;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
