package sg.ec;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class ItemUseEvent extends CancellableEvent {
   private final InteractionHand hand;
   private final ItemStack stack;

   public ItemUseEvent(ItemStack var1, InteractionHand var2) {
      this.stack = var1;
      this.hand = var2;
   }

   public InteractionHand getHand() {
      return this.hand;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getStack();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getHand();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ItemUseEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else {
         Object var3 = this.getStack();
         Object var4 = var2.getStack();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getHand();
            Object var6 = var2.getHand();
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }

   public ItemStack getStack() {
      return this.stack;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof ItemUseEvent;
   }

   @Override
   public String toString() {
      return "EventRightClickItemCheck(stack=" + this.getStack() + ", hand=" + this.getHand() + ")";
   }
}
