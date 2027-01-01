package sg.ec;

import net.minecraft.client.player.AbstractClientPlayer;

public class RenderHandEvent extends CancellableEvent {
   private int intValue;
   private AbstractClientPlayer abstractClientPlayer;

   public void setColor(int var1) {
      this.intValue = var1;
   }

   public int getColor() {
      return this.intValue;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof RenderHandEvent;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof RenderHandEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (this.getColor() != var2.getColor()) {
            return false;
         }

         Object var3 = this.setPlayer();
         Object var4 = var2.setPlayer();
         return var3 == null ? var4 == null : var3.equals(var4);
      }
   }

   public void setPlayer(AbstractClientPlayer var1) {
      this.abstractClientPlayer = var1;
   }

   public RenderHandEvent(AbstractClientPlayer var1, int var2) {
      this.abstractClientPlayer = var1;
      this.intValue = var2;
   }

   public AbstractClientPlayer setPlayer() {
      return this.abstractClientPlayer;
   }

   @Override
   public String toString() {
      return "EventRenderOwnHandsAlpha(player=" + this.setPlayer() + ", color=" + this.getColor() + ")";
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getColor();
      Object var3 = this.setPlayer();
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }
}
