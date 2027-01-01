package sg.ec;

import net.minecraft.world.entity.Entity;

public class AttackEvent extends CancellableEvent {
   private Entity target;

   public void setTarget(Entity var1) {
      this.target = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof AttackEvent;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getTarget();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }

   public Entity getTarget() {
      return this.target;
   }

   public AttackEvent(Entity var1) {
      this.target = var1;
   }

   @Override
   public String toString() {
      return "EventAttack(target=" + this.getTarget() + ")";
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof AttackEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.getTarget();
         Object var4 = var2.getTarget();
         return var3 == null ? var4 == null : var3.equals(var4);
      }
   }
}
