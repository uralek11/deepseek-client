package sg.ec;


public class SkyColorEvent extends CancellableEvent {
   private final int color;

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof SkyColorEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : this.getColor() == var2.getColor();
      }
   }

   public SkyColorEvent(int var1) {
      this.color = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      return var2 * 59 + this.getColor();
   }

   @Override
   public String toString() {
      return "EventSky(skyColor=" + this.getColor() + ")";
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof SkyColorEvent;
   }

   public int getColor() {
      return this.color;
   }
}
