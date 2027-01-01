package sg.ec;

import net.minecraft.world.item.ItemStack;

public class ArmorRenderEvent extends CancellableEvent {
   private int color = -1;
   private final boolean humanoidArmor;
   private final ItemStack stack;

   public int getColor() {
      return this.color;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public void setColor(int var1) {
      this.color = var1;
   }

   public ArmorRenderEvent(ItemStack var1, boolean var2) {
      this.stack = var1;
      this.humanoidArmor = var2;
   }

   public boolean isHumanoidArmor() {
      return this.humanoidArmor;
   }
}
