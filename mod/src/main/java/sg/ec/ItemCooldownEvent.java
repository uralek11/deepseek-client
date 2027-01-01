package sg.ec;

import net.minecraft.world.item.ItemStack;

public class ItemCooldownEvent extends Event {
   private int cooldownTicks;
   private final ItemStack itemStack;

   public ItemCooldownEvent(ItemStack var1, int var2) {
      this.itemStack = var1;
      this.cooldownTicks = var2;
   }

   public void setCooldownTicks(int var1) {
      this.cooldownTicks = var1;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getCooldownTicks();
      Object var3 = this.getItemStack();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ItemCooldownEvent var2)) {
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

   @Override
   public String toString() {
      return "EventCooldown(stack=" + this.getItemStack() + ", ticks=" + this.getCooldownTicks() + ")";
   }

   public int getCooldownTicks() {
      return this.cooldownTicks;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof ItemCooldownEvent;
   }
}
