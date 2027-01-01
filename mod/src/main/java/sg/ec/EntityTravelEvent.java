package sg.ec;

import net.minecraft.world.entity.LivingEntity;

public class EntityTravelEvent extends CancellableEvent {
   private final LivingEntity entity;

   public LivingEntity getEntity() {
      return this.entity;
   }

   public EntityTravelEvent(LivingEntity var1) {
      this.entity = var1;
   }
}
