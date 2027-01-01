package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;

public class HandRenderEvent extends CancellableEvent {
   private PoseStack poseStack;
   private InteractionHand hand;
   private SubmitNodeCollector submitNodeCollector;
   private int lightCoords;

   @Override
   public String toString() {
      return "EventViewModel(poseStack=" + this.getPoseStack() + ", hand=" + this.getHand() + ")";
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof HandRenderEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else {
         Object var3 = this.getPoseStack();
         Object var4 = var2.getPoseStack();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getHand();
            Object var6 = var2.getHand();
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getPoseStack();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getHand();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   public void setPoseStack(PoseStack var1) {
      this.poseStack = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof HandRenderEvent;
   }

   public HandRenderEvent(PoseStack var1, InteractionHand var2) {
      this.poseStack = var1;
      this.hand = var2;
   }

   public HandRenderEvent(PoseStack var1, InteractionHand var2, SubmitNodeCollector var3, int var4) {
      this.poseStack = var1;
      this.hand = var2;
      this.submitNodeCollector = var3;
      this.lightCoords = var4;
   }

   public SubmitNodeCollector getSubmitNodeCollector() {
      return this.submitNodeCollector;
   }

   public int getLightCoords() {
      return this.lightCoords;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public void setPoseStack(InteractionHand var1) {
      this.hand = var1;
   }

   public InteractionHand getHand() {
      return this.hand;
   }
}
