package sg.ec;


public class FovEvent extends CancellableEvent {
   private float fov;

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      return var2 * 59 + Float.floatToIntBits(this.getFov());
   }

   public FovEvent(float var1) {
      this.fov = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof FovEvent;
   }

   @Override
   public String toString() {
      return "EventFov(fov=" + this.getFov() + ")";
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof FovEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : Float.compare(this.getFov(), var2.getFov()) == 0;
      }
   }

   public float getFov() {
      return this.fov;
   }

   public void setFov(float var1) {
      this.fov = var1;
   }
}
