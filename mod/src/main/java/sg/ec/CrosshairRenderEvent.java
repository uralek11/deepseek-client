package sg.ec;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class CrosshairRenderEvent extends CancellableEvent {
   private boolean forceCrosshair;
   private final GuiGraphicsExtractor graphics;
   private final DeltaTracker deltaTracker;

   public boolean isForceCrosshair() {
      return this.forceCrosshair;
   }

   public GuiGraphicsExtractor getGraphics() {
      return this.graphics;
   }

   public CrosshairRenderEvent(GuiGraphicsExtractor var1, DeltaTracker var2) {
      this.graphics = var1;
      this.deltaTracker = var2;
   }

   public DeltaTracker getDeltaTracker() {
      return this.deltaTracker;
   }

   public void setForceCrosshair(boolean var1) {
      this.forceCrosshair = var1;
   }
}
