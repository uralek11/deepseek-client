package sg.ec;


public class NoPushEvent extends CancellableEvent {
   public final NoPushEvent.NoPushCause noPushCause;

   public NoPushEvent.NoPushCause getType() {
      return this.noPushCause;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof NoPushEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.getType();
         Object var4 = var2.getType();
         return var3 == null ? var4 == null : var3.equals(var4);
      }
   }

   @Override
   public String toString() {
      return "EventNoPush(noPushType=" + this.getType() + ")";
   }

   public NoPushEvent(NoPushEvent.NoPushCause var1) {
      this.noPushCause = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getType();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof NoPushEvent;
   }

   public enum NoPushCause {
      Block,
      Water,
      Player,
      FishingRod;
   }
}
