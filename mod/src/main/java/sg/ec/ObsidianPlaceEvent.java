package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

public class ObsidianPlaceEvent extends Event {
   private final Block block;
   private final BlockPos pos;

   public Block getBlock() {
      return this.block;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getBlock();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getPos();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   @Override
   public String toString() {
      return "EventPlaceBlock(block=" + this.getBlock() + ", pos=" + this.getPos() + ")";
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public ObsidianPlaceEvent(Block var1, BlockPos var2) {
      this.block = var1;
      this.pos = var2;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof ObsidianPlaceEvent;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ObsidianPlaceEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else {
         Object var3 = this.getBlock();
         Object var4 = var2.getBlock();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getPos();
            Object var6 = var2.getPos();
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }
}
