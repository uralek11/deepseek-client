package sg.ec;

import net.minecraft.world.entity.Entity;

public class TotemPopEvent extends Event {
   private final Entity entity;

   public TotemPopEvent(Entity var1) {
      this.entity = var1;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
