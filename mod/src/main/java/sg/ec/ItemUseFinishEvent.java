package sg.ec;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemUseFinishEvent extends CancellableEvent {
   private LivingEntity entity;
   private Level level;
   private ItemStack itemStack;

   public LivingEntity getEntity() {
      return this.entity;
   }

   public Level setLevel() {
      return this.level;
   }

   public ItemUseFinishEvent(ItemStack var1, Level var2, LivingEntity var3) {
      this.itemStack = var1;
      this.level = var2;
      this.entity = var3;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getItemStack();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.setLevel();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      Object var5 = this.getEntity();
      return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
   }

   public void setItemStack(ItemStack var1) {
      this.itemStack = var1;
   }

   public void setEntity(LivingEntity var1) {
      this.entity = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof ItemUseFinishEvent;
   }

   @Override
   public String toString() {
      return "EventUseFinish(stack=" + this.getItemStack() + ", level=" + this.setLevel() + ", entity=" + this.getEntity() + ")";
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ItemUseFinishEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.getItemStack();
         Object var4 = var2.getItemStack();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.setLevel();
            Object var6 = var2.setLevel();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.getEntity();
               Object var8 = var2.getEntity();
               return var7 == null ? var8 == null : var7.equals(var8);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public void setLevel(Level var1) {
      this.level = var1;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }
}
