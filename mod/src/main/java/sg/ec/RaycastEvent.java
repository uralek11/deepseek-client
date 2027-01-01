package sg.ec;

import net.minecraft.world.phys.Vec3;

public class RaycastEvent extends CancellableEvent {
   private Vec3 origin;
   private float yaw;
   private float pitch;

   public void setYaw(float var1) {
      this.yaw = var1;
   }

   public void setOrigin(Vec3 var1) {
      this.origin = var1;
   }

   public Vec3 setOrigin() {
      return this.origin;
   }

   public RaycastEvent(Vec3 var1, float var2, float var3) {
      this.origin = var1;
      this.yaw = var2;
      this.pitch = var3;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof RaycastEvent;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof RaycastEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (Float.compare(this.getYaw(), var2.getYaw()) != 0) {
            return false;
         }

         if (Float.compare(this.getPitch(), var2.getPitch()) != 0) {
            return false;
         }

         Object var3 = this.setOrigin();
         Object var4 = var2.setOrigin();
         return var3 == null ? var4 == null : var3.equals(var4);
      }
   }

   public float getYaw() {
      return this.yaw;
   }

   public float getPitch() {
      return this.pitch;
   }

   public void setPitch(float var1) {
      this.pitch = var1;
   }

   @Override
   public String toString() {
      return "EventMouseOver(position=" + this.setOrigin() + ", yaw=" + this.getYaw() + ", pitch=" + this.getPitch() + ")";
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getYaw());
      var2 = var2 * 59 + Float.floatToIntBits(this.getPitch());
      Object var3 = this.setOrigin();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }
}
