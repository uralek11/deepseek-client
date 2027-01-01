package sg.ec;

import net.minecraft.world.entity.Entity;

public class EntityTraceEvent extends CancellableEvent {
   private final Entity entity;

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof EntityTraceEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.getEntity();
         Object var4 = var2.getEntity();
         return var3 == null ? var4 == null : var3.equals(var4);
      }
   }

   public EntityTraceEvent(Entity var1) {
      this.entity = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof EntityTraceEvent;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getEntity();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }

   public Entity getEntity() {
      return this.entity;
   }

   @Override
   public String toString() {
      return "EventEntityRayTrace(entity=" + this.getEntity() + ")";
   }
}
