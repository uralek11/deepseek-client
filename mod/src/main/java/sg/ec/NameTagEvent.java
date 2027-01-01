package sg.ec;

import net.minecraft.world.entity.Entity;

public class NameTagEvent extends CancellableEvent {
   private final NameTagEvent.NameTagType nameTagType;
   private final Entity entity;

   public NameTagEvent.NameTagType getType() {
      return this.nameTagType;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public NameTagEvent(Entity var1, NameTagEvent.NameTagType var2) {
      this.entity = var1;
      this.nameTagType = var2;
   }

   public enum NameTagType {
      NAME,
      SCORE;
   }
}
