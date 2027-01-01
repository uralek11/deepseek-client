package sg.ec;

import net.minecraft.client.player.AbstractClientPlayer;

public class HandVisibilityEvent extends CancellableEvent {
   private boolean invisible;
   private AbstractClientPlayer player;

   public HandVisibilityEvent(AbstractClientPlayer var1, boolean var2) {
      this.player = var1;
      this.invisible = var2;
   }

   public boolean isInvisible() {
      return this.invisible;
   }

   @Override
   public String toString() {
      return "EventRenderOwnHands(player=" + this.getPlayer() + ", invisible=" + this.isInvisible() + ")";
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof HandVisibilityEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (this.isInvisible() != var2.isInvisible()) {
            return false;
         }

         Object var3 = this.getPlayer();
         Object var4 = var2.getPlayer();
         return var3 == null ? var4 == null : var3.equals(var4);
      }
   }

   public AbstractClientPlayer getPlayer() {
      return this.player;
   }

   public void getPlayer(AbstractClientPlayer var1) {
      this.player = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof HandVisibilityEvent;
   }

   public void setInvisible(boolean var1) {
      this.invisible = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + (this.isInvisible() ? 79 : 97);
      Object var3 = this.getPlayer();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }
}
