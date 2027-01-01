package sg.ec;

import net.minecraft.world.entity.Entity;

public class EntityInvisibilityEvent extends CancellableEvent {
   private final Entity entity;
   private final boolean armorStand;

   public EntityInvisibilityEvent(Entity var1, boolean var2) {
      this.entity = var1;
      this.armorStand = var2;
   }

   public boolean isArmorStand() {
      return this.armorStand;
   }

   public Entity getEntity() {
      return this.entity;
   }
}
