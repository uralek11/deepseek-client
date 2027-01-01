package sg.ec;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public class EntityHitboxEvent extends CancellableEvent {
   private AABB box;
   private float expansion;
   private Entity entity;

   public EntityHitboxEvent(Entity var1, AABB var2, float var3) {
      this.entity = var1;
      this.box = var2;
      this.expansion = var3;
   }

   public float getExpansion() {
      return this.expansion;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getExpansion());
      Object var3 = this.getEntity();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getBox();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   public void setBox(AABB var1) {
      this.box = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof EntityHitboxEvent;
   }

   @Override
   public String toString() {
      return "EventShowHitbox(entity=" + this.getEntity() + ", box=" + this.getBox() + ", inflateAmount=" + this.getExpansion() + ")";
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof EntityHitboxEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else if (Float.compare(this.getExpansion(), var2.getExpansion()) != 0) {
         return false;
      } else {
         Object var3 = this.getEntity();
         Object var4 = var2.getEntity();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getBox();
            Object var6 = var2.getBox();
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }

   public Entity getEntity() {
      return this.entity;
   }

   public void setEntity(Entity var1) {
      this.entity = var1;
   }

   public AABB getBox() {
      return this.box;
   }

   public EntityHitboxEvent() {
   }

   public void setExpansion(float var1) {
      this.expansion = var1;
   }
}
