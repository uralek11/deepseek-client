package sg.ec;

import net.minecraft.world.entity.Entity;

public class EntityInteractEvent extends CancellableEvent {
   private Entity entity;

   public EntityInteractEvent(Entity var1) {
      this.entity = var1;
   }
}
