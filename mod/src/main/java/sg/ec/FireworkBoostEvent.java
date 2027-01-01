package sg.ec;

import net.minecraft.world.phys.Vec3;

public class FireworkBoostEvent extends Event {
   private Vec3 velocity;
   private Vec3 rotation;
   private Vec3 boost;

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getRotation();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getVelocity();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      Object var5 = this.setVelocity();
      return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
   }

   public Vec3 getVelocity() {
      return this.velocity;
   }

   public void getVelocity(Vec3 var1) {
      this.rotation = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof FireworkBoostEvent;
   }

   public void setVelocity(Vec3 var1) {
      this.velocity = var1;
   }

   @Override
   public String toString() {
      return "EventFireworkBoost(rotation=" + this.getRotation() + ", velocity=" + this.getVelocity() + ", boostMultiplier=" + this.setVelocity() + ")";
   }

   public Vec3 getRotation() {
      return this.rotation;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof FireworkBoostEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.getRotation();
         Object var4 = var2.getRotation();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getVelocity();
            Object var6 = var2.getVelocity();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.setVelocity();
               Object var8 = var2.setVelocity();
               return var7 == null ? var8 == null : var7.equals(var8);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public void setBoost(Vec3 var1) {
      this.boost = var1;
   }

   public FireworkBoostEvent(Vec3 var1, Vec3 var2, Vec3 var3) {
      this.rotation = var1;
      this.velocity = var2;
      this.boost = var3;
   }

   public Vec3 setVelocity() {
      return this.boost;
   }
}
