package sg.ec;

public final class HudBackgroundRenderer {
   public static void drawGradientBackground(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      if (!(var2 <= 0.0F) && !(var3 <= 0.0F) && !(var4 <= 0.0F)) {
         int var9 = ThemeColor.HUD_BACKGROUND.applyAlpha(var4);
         int var10 = getAccentColor();
         RoundedRectShader.drawBlurRectUniformDefault(
            var0, var1, var2, var3, var5, ColorUtil.applyAlphaFactor(var9, var4 - 0.12F), ColorUtil.applyAlphaFactor(var9, var4 - 0.4F), 3.0F, var4
         );
      }
   }

   public static int getAccentColor() {
      return ThemeColor.HUD_ACCENT.getColor();
   }

   public static int getAccentColorWithAlpha(float var0) {
      return ThemeColor.HUD_ACCENT.applyAlpha(var0);
   }

   public static int getTextColorWithAlpha(float var0) {
      return ThemeColor.HUD_TEXT.applyAlpha(var0);
   }

   private HudBackgroundRenderer() {
   }

   public static void getAccentColorWithAlpha(float var0, float var1, float var2, float var3) {
      getTextColorWithAlpha(var0, var1, var2, var3, 1.0F);
   }

   public static void getTextColorWithAlpha(float var0, float var1, float var2, float var3, float var4) {
      drawGradientBackground(var0, var1, var2, var3, var4, 5.0F, 5.0F, 5.0F, 5.0F);
   }
}
