package sg.ec;


public class AspectRatioEvent extends CancellableEvent {
   private float aspectRatio;

   public void setAspectRatio(float var1) {
      this.aspectRatio = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof AspectRatioEvent;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      return var2 * 59 + Float.floatToIntBits(this.getAspectRatio());
   }

   public float getAspectRatio() {
      return this.aspectRatio;
   }

   @Override
   public String toString() {
      return "EventAspectRatio(aspectRatio=" + this.getAspectRatio() + ")";
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof AspectRatioEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : Float.compare(this.getAspectRatio(), var2.getAspectRatio()) == 0;
      }
   }

   public AspectRatioEvent(float var1) {
      this.aspectRatio = var1;
   }
}
