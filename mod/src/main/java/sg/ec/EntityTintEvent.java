package sg.ec;


public class EntityTintEvent extends Event {
   private int intValue;

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      return var2 * 59 + this.getColor();
   }

   public int getColor() {
      return this.intValue;
   }

   public EntityTintEvent(int var1) {
      this.intValue = var1;
   }

   public void setColor(int var1) {
      this.intValue = var1;
   }

   @Override
   public String toString() {
      return "EventSeeInvisiblesRender(color=" + this.getColor() + ")";
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof EntityTintEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : this.getColor() == var2.getColor();
      }
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof EntityTintEvent;
   }
}
