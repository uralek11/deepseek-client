package sg.ec;


public class SprintEvent extends Event {
   private boolean sprinting;

   public boolean isSprinting() {
      return this.sprinting;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      return var2 * 59 + (this.isSprinting() ? 79 : 97);
   }

   @Override
   public String toString() {
      return "EventAutoSprint(sprint=" + this.isSprinting() + ")";
   }

   public void setSprinting(boolean var1) {
      this.sprinting = var1;
   }

   public SprintEvent(boolean var1) {
      this.sprinting = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof SprintEvent;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof SprintEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : this.isSprinting() == var2.isSprinting();
      }
   }
}
