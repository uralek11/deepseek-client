package sg.ec;


public class RotationEvent extends CancellableEvent {
   private float pitch;
   private float yaw;

   public void setYaw(float var1) {
      this.yaw = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getYaw());
      return var2 * 59 + Float.floatToIntBits(this.getPitch());
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof RotationEvent;
   }

   public float getYaw() {
      return this.yaw;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof RotationEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else {
         return Float.compare(this.getYaw(), var2.getYaw()) != 0 ? false : Float.compare(this.getPitch(), var2.getPitch()) == 0;
      }
   }

   public float getPitch() {
      return this.pitch;
   }

   @Override
   public String toString() {
      return "EventNoRotate(yaw=" + this.getYaw() + ", pitch=" + this.getPitch() + ")";
   }

   public RotationEvent(float var1, float var2) {
      this.yaw = var1;
      this.pitch = var2;
   }

   public void setPitch(float var1) {
      this.pitch = var1;
   }
}
