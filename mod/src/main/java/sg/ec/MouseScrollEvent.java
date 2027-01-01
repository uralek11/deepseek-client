package sg.ec;


public class MouseScrollEvent extends CancellableEvent {
   private double scrollDelta;

   public double getScrollDelta() {
      return this.scrollDelta;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof MouseScrollEvent;
   }

   @Override
   public String toString() {
      return "EventMouseScroll(delta=" + this.getScrollDelta() + ")";
   }

   public void setScrollDelta(double var1) {
      this.scrollDelta = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      long var3 = Double.doubleToLongBits(this.getScrollDelta());
      return var2 * 59 + (int)(var3 >>> 32 ^ var3);
   }

   public MouseScrollEvent(double var1) {
      this.scrollDelta = var1;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof MouseScrollEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : Double.compare(this.getScrollDelta(), var2.getScrollDelta()) == 0;
      }
   }
}
