package sg.ec;


public class LookEvent extends Event {
   private float pitch;
   private float yaw;

   public LookEvent(float var1, float var2) {
      this.yaw = var1;
      this.pitch = var2;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof LookEvent;
   }

   public float getYaw() {
      return this.yaw;
   }

   public float getPitch() {
      return this.pitch;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof LookEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else {
         return Float.compare(this.getYaw(), var2.getYaw()) != 0 ? false : Float.compare(this.getPitch(), var2.getPitch()) == 0;
      }
   }

   public void setYaw(float var1) {
      this.yaw = var1;
   }

   public void setPitch(float var1) {
      this.pitch = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getYaw());
      return var2 * 59 + Float.floatToIntBits(this.getPitch());
   }

   @Override
   public String toString() {
      return "EventElytraRotation(yaw=" + this.getYaw() + ", pitch=" + this.getPitch() + ")";
   }
}
