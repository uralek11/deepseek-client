package sg.ec;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class HudRenderEvent extends CancellableEvent {
   private final DeltaTracker deltaTracker;
   private final GuiGraphicsExtractor graphics;

   public DeltaTracker getDeltaTracker() {
      return this.deltaTracker;
   }

   public GuiGraphicsExtractor getGraphics() {
      return this.graphics;
   }

   public HudRenderEvent(GuiGraphicsExtractor var1, DeltaTracker var2) {
      this.graphics = var1;
      this.deltaTracker = var2;
   }
}
