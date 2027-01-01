package sg.ec;

import net.minecraft.world.InteractionHand;

public class SwingDurationEvent extends CancellableEvent {
   private final InteractionHand interactionHand;
   private int duration;

   public void setDuration(int var1) {
      this.duration = var1;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof SwingDurationEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (this.getDuration() != var2.getDuration()) {
            return false;
         }

         Object var3 = this.getHand();
         Object var4 = var2.getHand();
         return var3 == null ? var4 == null : var3.equals(var4);
      }
   }

   public int getDuration() {
      return this.duration;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof SwingDurationEvent;
   }

   public InteractionHand getHand() {
      return this.interactionHand;
   }

   public SwingDurationEvent(int var1, InteractionHand var2) {
      this.duration = var1;
      this.interactionHand = var2;
   }

   @Override
   public String toString() {
      return "EventSwingSpeed(swipeSpeed=" + this.getDuration() + ", hand=" + this.getHand() + ")";
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getDuration();
      Object var3 = this.getHand();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }
}
