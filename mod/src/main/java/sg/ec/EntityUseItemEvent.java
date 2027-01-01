package sg.ec;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class EntityUseItemEvent extends Event {
   private final ItemStack itemStack;
   private final LivingEntity entity;

   public ItemStack getStack() {
      return this.itemStack;
   }

   public EntityUseItemEvent(LivingEntity var1, ItemStack var2) {
      this.entity = var1;
      this.itemStack = var2;
   }

   public LivingEntity getEntity() {
      return this.entity;
   }
}
