package sg.ec;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class HotbarPanelEvent extends CancellableEvent {
   private final boolean offhandVisible;
   private final GuiGraphicsExtractor graphics;
   private final int panelY;
   private final int panelX;
   private final DeltaTracker deltaTracker;
   private final boolean offhandRight;

   public DeltaTracker getDeltaTracker() {
      return this.deltaTracker;
   }

   public boolean isOffhandRight() {
      return this.offhandRight;
   }

   public int getX() {
      return this.panelX;
   }

   public HotbarPanelEvent(GuiGraphicsExtractor var1, DeltaTracker var2, int var3, int var4, boolean var5, boolean var6) {
      this.graphics = var1;
      this.deltaTracker = var2;
      this.panelX = var3;
      this.panelY = var4;
      this.offhandRight = var5;
      this.offhandVisible = var6;
   }

   public boolean isOffhandVisible() {
      return this.offhandVisible;
   }

   public int getY() {
      return this.panelY;
   }

   public GuiGraphicsExtractor getGraphics() {
      return this.graphics;
   }
}
