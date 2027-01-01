package sg.ec;


public class TickDeltaEvent extends Event {
   private float tickDelta;

   public TickDeltaEvent(float var1) {
      this.tickDelta = var1;
   }

   public void setTickDelta(float var1) {
      this.tickDelta = var1;
   }

   public TickDeltaEvent() {
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof TickDeltaEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : Float.compare(this.getTickDelta(), var2.getTickDelta()) == 0;
      }
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      return var2 * 59 + Float.floatToIntBits(this.getTickDelta());
   }

   @Override
   public String toString() {
      return "EventGameSpeed(speed=" + this.getTickDelta() + ")";
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof TickDeltaEvent;
   }

   public float getTickDelta() {
      return this.tickDelta;
   }
}
