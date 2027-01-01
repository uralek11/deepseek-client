package sg.ec;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;

public class BlockUseEvent extends CancellableEvent {
   private InteractionHand hand;
   private BlockHitResult hitResult;
   private LocalPlayer player;
   private ClientLevel clientLevel;

   public void setHitResult(BlockHitResult var1) {
      this.hitResult = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof BlockUseEvent;
   }

   public void setHitResult(ClientLevel var1) {
      this.clientLevel = var1;
   }

   public LocalPlayer getPlayer() {
      return this.player;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getPlayer();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getLevel();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      Object var5 = this.setHand();
      var2 = var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      Object var6 = this.getHitResult();
      return var2 * 59 + (var6 == null ? 43 : var6.hashCode());
   }

   public ClientLevel getLevel() {
      return this.clientLevel;
   }

   @Override
   public String toString() {
      return "EventClickBlockRight(player="
         + this.getPlayer()
         + ", level="
         + this.getLevel()
         + ", hand="
         + this.setHand()
         + ", hitResult="
         + this.getHitResult()
         + ")";
   }

   public void setHitResult(LocalPlayer var1) {
      this.player = var1;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof BlockUseEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.getPlayer();
         Object var4 = var2.getPlayer();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getLevel();
            Object var6 = var2.getLevel();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.setHand();
               Object var8 = var2.setHand();
               if (var7 == null ? var8 == null : var7.equals(var8)) {
                  Object var9 = this.getHitResult();
                  Object var10 = var2.getHitResult();
                  return var9 == null ? var10 == null : var9.equals(var10);
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public BlockUseEvent(LocalPlayer var1, ClientLevel var2, InteractionHand var3, BlockHitResult var4) {
      this.player = var1;
      this.clientLevel = var2;
      this.hand = var3;
      this.hitResult = var4;
   }

   public BlockHitResult getHitResult() {
      return this.hitResult;
   }

   public void setHand(InteractionHand var1) {
      this.hand = var1;
   }

   public InteractionHand setHand() {
      return this.hand;
   }
}
