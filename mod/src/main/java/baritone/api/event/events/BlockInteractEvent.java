package baritone.api.event.events;

import net.minecraft.core.BlockPos;

public final class BlockInteractEvent {
   private final BlockPos pos;
   private final BlockInteractEvent.Type type;

   public final BlockPos getPos() {
      return this.pos;
   }

   public BlockInteractEvent(BlockPos var1, BlockInteractEvent.Type var2) {
      this.pos = var1;
      this.type = var2;
   }

   public final BlockInteractEvent.Type getType() {
      return this.type;
   }

   public enum Type {
      START_BREAK,
      USE;
   }
}
