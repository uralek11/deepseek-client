package sg.ec;


public class DropItemEvent extends CancellableEvent {
   private final int slot;

   public DropItemEvent(int var1) {
      this.slot = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof DropItemEvent;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof DropItemEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : this.getSlot() == var2.getSlot();
      }
   }

   @Override
   public String toString() {
      return "EventDropItem(slot=" + this.getSlot() + ")";
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      return var2 * 59 + this.getSlot();
   }

   public int getSlot() {
      return this.slot;
   }
}
