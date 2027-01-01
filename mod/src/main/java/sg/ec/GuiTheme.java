package sg.ec;

public final class GuiTheme {
   public static final int PANEL_BACKGROUND = ColorUtil.rgb(16, 16, 19, 255);

   public static int getModuleBackground() {
      return ThemeColor.MODULE_BACKGROUND.getColor();
   }

   private GuiTheme() {
   }

   public static int getPanelBackground() {
      return ThemeColor.HUD_BACKGROUND.getColor();
   }

   public static int getDimmedText() {
      return ColorUtil.parseHex(ThemeColor.SETTING_TEXT_DIM.getColor(), 0.55F);
   }

   public static int getOverlayBackground() {
      return ThemeColor.HUD_BACKGROUND.getColor();
   }

   public static void drawBackground(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      drawBackground(var0, var1, var2, var3, var4, var5, var6, true);
   }

   private static void drawBackground(float var0, float var1, float var2, float var3, float var4, float var5, float var6, boolean var7) {
      if (!(var6 <= 0.001F)) {
         if (var7) {
            RoundedRectShader.drawBlurRectUniformDefault(
               var0,
               var1,
               var2,
               var3,
               var4,
               ColorUtil.applyAlphaFactor(getOverlayBackground(), var6 - 0.06F),
               ColorUtil.applyAlphaFactor(getOverlayBackground(), var6 - 0.4F),
               4.0F,
               var6
            );
         } else {
            RoundedRectShader.drawBlurRectUniformDefault(var0, var1, var2, var3, var4, ColorUtil.applyAlphaFactor(getOverlayBackground(), var6));
         }

         if (var5 > 0.001F) {
            RoundedRectShader.drawBlurRectUniformDefault(
               var0, var1, var2, var3, var4, ColorUtil.applyAlphaFactor(HudBackgroundRenderer.getAccentColor(), var6 * var5)
            );
         }

         RoundedRectShader.drawGlowRectCorners(var0, var1, var2, var3, var4, 0.5F, getBorder(), var6 * 0.75F);
      }
   }

   public static int drawBackground(int var0, float var1) {
      return ColorUtil.applyAlphaFactor(var0, var1);
   }

   public static int drawBackground() {
      return ThemeColor.ACCENT.getColor();
   }

   public static void getPanelBackground(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      drawBackground(var0, var1, var2, var3, var4, var5, var6, false);
   }

   public static int getInactiveText() {
      return ThemeColor.MODULE_TEXT_OFF.getColor();
   }

   public static int getHeaderText() {
      return ThemeColor.HEADER_TEXT.getColor();
   }

   public static int getBorder() {
      return ThemeColor.SETTING_BORDER.getColor();
   }

   public static int getOutline() {
      return ThemeColor.OUTLINE.getColor();
   }
}
