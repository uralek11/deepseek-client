package sg.ec;

import net.minecraft.world.item.ItemStack;

public class ItemCooldownStartEvent extends Event {
   private int totalTicks;
   private int remainingTicks;
   private float cooldownPercent;
   private final ItemStack itemStack;

   public int getRemainingTicks() {
      return this.remainingTicks;
   }

   @Override
   public String toString() {
      return "EventCooldownTracker(stack="
         + this.getItemStack()
         + ", cooldown="
         + this.getCooldownPercent()
         + ", remainingTicks="
         + this.getRemainingTicks()
         + ", totalTicks="
         + this.getTotalTicks()
         + ")";
   }

   public void setCooldownPercent(float var1) {
      this.cooldownPercent = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getCooldownPercent());
      var2 = var2 * 59 + this.getRemainingTicks();
      var2 = var2 * 59 + this.getTotalTicks();
      Object var3 = this.getItemStack();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }

   public int getTotalTicks() {
      return this.totalTicks;
   }

   public ItemCooldownStartEvent(ItemStack var1, float var2, int var3, int var4) {
      this.itemStack = var1;
      this.cooldownPercent = var2;
      this.remainingTicks = var3;
      this.totalTicks = var4;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof ItemCooldownStartEvent;
   }

   public void setRemainingTicks(int var1) {
      this.remainingTicks = var1;
   }

   public void setTotalTicks(int var1) {
      this.totalTicks = var1;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public ItemCooldownStartEvent(ItemStack var1, float var2) {
      this(var1, var2, 0, 0);
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ItemCooldownStartEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (Float.compare(this.getCooldownPercent(), var2.getCooldownPercent()) != 0) {
            return false;
         }

         if (this.getRemainingTicks() != var2.getRemainingTicks()) {
            return false;
         }

         if (this.getTotalTicks() != var2.getTotalTicks()) {
            return false;
         }

         Object var3 = this.getItemStack();
         Object var4 = var2.getItemStack();
         return var3 == null ? var4 == null : var3.equals(var4);
      }
   }

   public float getCooldownPercent() {
      return this.cooldownPercent;
   }
}
