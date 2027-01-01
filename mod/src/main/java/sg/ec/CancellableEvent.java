package sg.ec;


public abstract class CancellableEvent extends Event {
   private boolean cancelled;

   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }

   public boolean isCancelled() {
      return this.cancelled;
   }
}
