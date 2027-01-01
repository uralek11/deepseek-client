package sg.ec;


public class NoSlowEvent extends CancellableEvent {
   private static final String EVENTNOSLOW = "EventNoSlow()";

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else {
         return !(var1 instanceof NoSlowEvent var2) ? false : var2.canEqual(this);
      }
   }

   @Override
   public int hashCode() {
      int var1 = 1;
      return 1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof NoSlowEvent;
   }

   @Override
   public String toString() {
      return EVENTNOSLOW;
   }
}
