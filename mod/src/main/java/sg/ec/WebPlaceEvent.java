package sg.ec;

import net.minecraft.core.BlockPos;

public class WebPlaceEvent extends CancellableEvent {
   private final BlockPos pos;

   public BlockPos getPos() {
      return this.pos;
   }

   public WebPlaceEvent(BlockPos var1) {
      this.pos = var1;
   }
}
