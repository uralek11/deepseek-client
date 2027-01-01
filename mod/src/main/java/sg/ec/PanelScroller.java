package sg.ec;

public final class PanelScroller {
   private float scrollX = Float.NaN;
   private static final float TOTAL_PADDING_X = 16.0F;
   private static final float MARGIN_Y = 8.0F;
   private static final float TOTAL_PADDING_Y = 16.0F;
   private static final float PANEL_WIDTH = 312.0F;
   private static final float OFFSET_Y = 8.0F;
   private static final float OFFSET_X = 8.0F;
   private static final float MARGIN_X = 8.0F;
   private float scrollY = Float.NaN;

   public MacroPanel.MacroPanelLayout applyScroll(MacroPanel.MacroPanelLayout var1, float var2, float var3) {
      return Float.isNaN(this.scrollX)
         ? var1
         : var1.withPosition(
            (OFFSET_X + this.scrollX * applyScroll(var1, var2)) / var1.scale(), (OFFSET_Y + this.scrollY * maxScrollY(var1, var3)) / var1.scale()
         );
   }

   private static float maxScrollY(MacroPanel.MacroPanelLayout var0, float var1) {
      return Math.max(0.0F, var1 - TOTAL_PADDING_Y - var0.height() * var0.scale());
   }

   public void applyScroll(float var1, float var2, MacroPanel.MacroPanelLayout var3, float var4, float var5) {
      float var6 = applyScroll(var3, var4);
      float var7 = maxScrollY(var3, var5);
      this.scrollX = var6 > 0.0F ? Math.clamp((var1 - MARGIN_X) / var6, 0.0F, 1.0F) : 0.0F;
      this.scrollY = var7 > 0.0F ? Math.clamp((var2 - MARGIN_Y) / var7, 0.0F, 1.0F) : 0.0F;
   }

   private static float applyScroll(MacroPanel.MacroPanelLayout var0, float var1) {
      return Math.max(0.0F, var1 - TOTAL_PADDING_X - PANEL_WIDTH * var0.scale());
   }
}
