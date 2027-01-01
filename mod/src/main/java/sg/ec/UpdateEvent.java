package sg.ec;


public class UpdateEvent extends Event {
   private static final String EVENTUPDATE = "EventUpdate()";

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else {
         return !(var1 instanceof UpdateEvent var2) ? false : var2.canEqual(this);
      }
   }

   @Override
   public int hashCode() {
      int var1 = 1;
      return 1;
   }

   @Override
   public String toString() {
      return EVENTUPDATE;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof UpdateEvent;
   }
}
