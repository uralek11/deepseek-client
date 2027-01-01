package sg.ec;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HitColorEvent extends Event {
   private int overlay;
   private int intValue;
   private final LivingEntityRenderState renderState;

   public int getColor() {
      return this.intValue;
   }

   public HitColorEvent(LivingEntityRenderState var1, int var2, int var3) {
      this.renderState = var1;
      this.intValue = var2;
      this.overlay = var3;
   }

   public int getOverlay() {
      return this.overlay;
   }

   public void setColor(int var1) {
      this.intValue = var1;
   }

   public LivingEntityRenderState getRenderState() {
      return this.renderState;
   }

   public void setOverlay(int var1) {
      this.overlay = var1;
   }
}
