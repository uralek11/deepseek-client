package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;

public class HandSwingEvent extends CancellableEvent {
   private AbstractClientPlayer abstractClientPlayer;
   private InteractionHand hand;
   private PoseStack poseStack;
   private float swingProgress;

   protected boolean canEqual(Object var1) {
      return var1 instanceof HandSwingEvent;
   }

   public float getSwingProgress() {
      return this.swingProgress;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public HandSwingEvent(AbstractClientPlayer var1, float var2, InteractionHand var3, PoseStack var4) {
      this.abstractClientPlayer = var1;
      this.swingProgress = var2;
      this.hand = var3;
      this.poseStack = var4;
   }

   public void setSwingProgress(float var1) {
      this.swingProgress = var1;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof HandSwingEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (Float.compare(this.getSwingProgress(), var2.getSwingProgress()) != 0) {
            return false;
         }

         Object var3 = this.getPlayer();
         Object var4 = var2.getPlayer();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getHand();
            Object var6 = var2.getHand();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.getPoseStack();
               Object var8 = var2.getPoseStack();
               return var7 == null ? var8 == null : var7.equals(var8);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getSwingProgress());
      Object var3 = this.getPlayer();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getHand();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      Object var5 = this.getPoseStack();
      return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
   }

   public AbstractClientPlayer getPlayer() {
      return this.abstractClientPlayer;
   }

   @Override
   public String toString() {
      return "EventSwingAnimation(player="
         + this.getPlayer()
         + ", swingProgress="
         + this.getSwingProgress()
         + ", hand="
         + this.getHand()
         + ", poseStack="
         + this.getPoseStack()
         + ")";
   }

   public void getPlayer(PoseStack var1) {
      this.poseStack = var1;
   }

   public InteractionHand getHand() {
      return this.hand;
   }

   public void setHand(InteractionHand var1) {
      this.hand = var1;
   }

   public void getPlayer(AbstractClientPlayer var1) {
      this.abstractClientPlayer = var1;
   }
}
