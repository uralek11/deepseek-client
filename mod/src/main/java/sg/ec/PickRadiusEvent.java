package sg.ec;

import net.minecraft.world.entity.Entity;

public class PickRadiusEvent extends CancellableEvent {
   private float radius;
   private Entity entity;

   protected boolean canEqual(Object var1) {
      return var1 instanceof PickRadiusEvent;
   }

   public PickRadiusEvent(Entity var1, float var2) {
      this.entity = var1;
      this.radius = var2;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getRadius());
      Object var3 = this.getEntity();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }

   public void setRadius(float var1) {
      this.radius = var1;
   }

   public void setEntity(Entity var1) {
      this.entity = var1;
   }

   public Entity getEntity() {
      return this.entity;
   }

   @Override
   public String toString() {
      return "EventHitBox(target=" + this.getEntity() + ", size=" + this.getRadius() + ")";
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof PickRadiusEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (Float.compare(this.getRadius(), var2.getRadius()) != 0) {
            return false;
         }

         Object var3 = this.getEntity();
         Object var4 = var2.getEntity();
         return var3 == null ? var4 == null : var3.equals(var4);
      }
   }

   public float getRadius() {
      return this.radius;
   }
}
