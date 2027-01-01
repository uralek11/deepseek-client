package sg.ec;

import net.minecraft.world.item.ItemStack;

public class ItemCooldownCancelEvent extends CancellableEvent {
   private ItemStack itemStack;
   private int intValue;

   @Override
   public String toString() {
      return "EventUseEnderPearl(itemStack=" + this.getItemStack() + ", cooldownTicks=" + this.getCooldownTicks() + ")";
   }

   public void setItemStack(ItemStack var1) {
      this.itemStack = var1;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ItemCooldownCancelEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (this.getCooldownTicks() != var2.getCooldownTicks()) {
            return false;
         }

         Object var3 = this.getItemStack();
         Object var4 = var2.getItemStack();
         return var3 == null ? var4 == null : var3.equals(var4);
      }
   }

   public ItemCooldownCancelEvent(ItemStack var1, int var2) {
      this.itemStack = var1;
      this.intValue = var2;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof ItemCooldownCancelEvent;
   }

   public void setCooldownTicks(int var1) {
      this.intValue = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getCooldownTicks();
      Object var3 = this.getItemStack();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public int getCooldownTicks() {
      return this.intValue;
   }
}
