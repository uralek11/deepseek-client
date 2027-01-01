package sg.ec;

import net.minecraft.world.entity.Entity;

public class CritParticleEvent extends CancellableEvent {
   private final Entity entity;

   public Entity getEntity() {
      return this.entity;
   }

   public CritParticleEvent(Entity var1) {
      this.entity = var1;
   }
}
