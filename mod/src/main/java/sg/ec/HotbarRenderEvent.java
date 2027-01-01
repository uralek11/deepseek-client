package sg.ec;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class HotbarRenderEvent extends Event {
   private final GuiGraphicsExtractor graphics;
   private final DeltaTracker deltaTracker;

   public GuiGraphicsExtractor getGraphics() {
      return this.graphics;
   }

   public DeltaTracker getDeltaTracker() {
      return this.deltaTracker;
   }

   public HotbarRenderEvent(GuiGraphicsExtractor var1, DeltaTracker var2) {
      this.graphics = var1;
      this.deltaTracker = var2;
   }
}
