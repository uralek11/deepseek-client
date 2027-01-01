package sg.ec;


public class CloseContainerEvent extends CancellableEvent {
   private int windowId;

   protected boolean canEqual(Object var1) {
      return var1 instanceof CloseContainerEvent;
   }

   public CloseContainerEvent(int var1) {
      this.windowId = var1;
   }

   public int getWindowId() {
      return this.windowId;
   }

   public void setWindowId(int var1) {
      this.windowId = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      return var2 * 59 + this.getWindowId();
   }

   @Override
   public String toString() {
      return "EventInventoryClose(windowId=" + this.getWindowId() + ")";
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof CloseContainerEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : this.getWindowId() == var2.getWindowId();
      }
   }
}
